package com.stackminds.odc_connect;

import com.jayway.jsonpath.JsonPath;
import com.stackminds.odc_connect.service.SmsSender;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Scénario : numéro du vivier, code OTP reçu par SMS, puis création du compte. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Tag("integration")
class RegistrationFlowTest {

	private static final String PHONE = "55523301";
	private static final String OTHER_PHONE = "54055094";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@MockitoBean
	private SmsSender smsSender;

	@Test
	void shouldCreateAccountOnlyAfterPhoneVerification() throws Exception {
		requestCode("00000001").andExpect(status().isUnprocessableContent());
		verify(smsSender, never()).send(anyString(), anyString());

		requestCode("+226" + PHONE).andExpect(status().isOk())
				.andExpect(jsonPath("$.phone").value(PHONE))
				.andExpect(jsonPath("$.expiresInSeconds").value(600));
		String code = sentCode(PHONE);
		requestCode(PHONE).andExpect(status().isTooManyRequests());

		verifyCode(PHONE, wrong(code)).andExpect(status().isUnprocessableContent());
		assertThat(attempts(PHONE)).isEqualTo(1);
		register(PHONE, "preuve-inventee", "otp@inscription.invalid").andExpect(status().isForbidden());
		mvc.perform(post("/api/participants").contentType(MediaType.APPLICATION_JSON)
				.content(participant(PHONE, "otp@inscription.invalid")))
				.andExpect(status().isUnauthorized());

		String token = JsonPath.read(verifyCode(PHONE, code).andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString(), "$.verificationToken");
		register(OTHER_PHONE, token, "otp@inscription.invalid").andExpect(status().isForbidden());
		// Une saisie refusée ne fait pas perdre la vérification.
		register(PHONE, token, "participant01@example.invalid").andExpect(status().isConflict());
		register(PHONE, token, "otp@inscription.invalid").andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("APPROVED"))
				.andExpect(jsonPath("$.phone").value(PHONE));
		// Numéro et mot de passe suffisent, sans validation par ODC.
		json("/api/auth/login", "{\"identifier\":\"%s\",\"password\":\"motdepasse1\"}".formatted(PHONE))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.role").value("PARTICIPANT"));

		assertThat(jdbc.queryForObject("select count(*) from participants p join vivier v on v.id = p.id_vivier "
				+ "where v.telephone = ?", Integer.class, PHONE)).isEqualTo(1);
		register(PHONE, token, "bis@inscription.invalid").andExpect(status().isForbidden());
		requestCode(PHONE).andExpect(status().isConflict());

		// Personne ne saisit de matricule : un second compte sans matricule doit passer.
		requestCode(OTHER_PHONE).andExpect(status().isOk());
		String otherToken = JsonPath.read(verifyCode(OTHER_PHONE, sentCode(OTHER_PHONE))
				.andReturn().getResponse().getContentAsString(), "$.verificationToken");
		register(OTHER_PHONE, otherToken, "autre@inscription.invalid").andExpect(status().isCreated())
				.andExpect(jsonPath("$.matriculeOdc").value(nullValue()));
	}

	@Test
	void shouldPersistLockAndExpiry() throws Exception {
		String phone = "07846946";
		requestCode(phone).andExpect(status().isOk());
		String code = sentCode(phone);

		jdbc.update("update codes_otp set date_expiration = now() - interval '1 second' where telephone = ?", phone);
		verifyCode(phone, code).andExpect(status().isUnprocessableContent());

		jdbc.update("update codes_otp set date_expiration = now() + interval '1 minute' where telephone = ?", phone);
		verifyCode(phone, wrong(code)).andExpect(status().isUnprocessableContent());
		verifyCode(phone, wrong(code)).andExpect(status().isUnprocessableContent());
		verifyCode(phone, wrong(code)).andExpect(status().isTooManyRequests());
		assertThat(attempts(phone)).isEqualTo(3);
		verifyCode(phone, code).andExpect(status().isTooManyRequests());
	}

	private ResultActions requestCode(String phone) throws Exception {
		return json("/api/registrations/otp", "{\"phone\":\"%s\"}".formatted(phone));
	}

	private ResultActions verifyCode(String phone, String code) throws Exception {
		return json("/api/registrations/otp/verification",
				"{\"phone\":\"%s\",\"code\":\"%s\"}".formatted(phone, code));
	}

	private ResultActions register(String phone, String token, String email) throws Exception {
		return json("/api/registrations",
				"{\"verificationToken\":\"%s\",\"participant\":%s}".formatted(token, participant(phone, email)));
	}

	private static String participant(String phone, String email) {
		return """
				{"phone":"%s","email":"%s","password":"motdepasse1",
				 "firstName":"Awa","lastName":"Sana"}""".formatted(phone, email);
	}

	private ResultActions json(String url, String body) throws Exception {
		return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body));
	}

	private String sentCode(String phone) {
		ArgumentCaptor<String> message = ArgumentCaptor.forClass(String.class);
		verify(smsSender).send(eq(phone), message.capture());
		Matcher matcher = Pattern.compile("[0-9]{6}").matcher(message.getValue());
		assertThat(matcher.find()).isTrue();
		return matcher.group();
	}

	private int attempts(String phone) {
		return jdbc.queryForObject("select tentatives from codes_otp where telephone = ?", Integer.class, phone);
	}

	private static String wrong(String code) {
		return code.equals("000000") ? "111111" : "000000";
	}
}
