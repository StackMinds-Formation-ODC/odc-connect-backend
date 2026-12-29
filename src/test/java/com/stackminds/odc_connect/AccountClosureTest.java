package com.stackminds.odc_connect;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Résiliation par le titulaire : plus de connexion, mais le compte reste et ODC peut le rétablir. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Tag("integration")
class AccountClosureTest {

	@Autowired
	private MockMvc mvc;

	@Test
	void shouldCloseParticipantAccountWithoutDeletingIt() throws Exception {
		String admin = token("admin@gmail.com", "admin123");
		int id = createdId(mvc.perform(post("/api/participants")
				.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
				.contentType(MediaType.APPLICATION_JSON).content("""
				{"phone":"+22605821530","email":"closure@example.invalid","password":"motdepasse1",
				 "firstName":"Awa","lastName":"Sana"}""")));
		String participant = token("closure@example.invalid", "motdepasse1");

		close("participants", participant, "faux").andExpect(status().isBadRequest());
		close("recruiters", participant, "motdepasse1").andExpect(status().isForbidden());
		close("participants", participant, "motdepasse1").andExpect(status().isNoContent());

		login("closure@example.invalid", "motdepasse1")
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.message")
						.value("Ce compte a été résilié. Vous pouvez vous réinscrire avec le même numéro."));
		// Le compte existe toujours : ODC peut le rétablir.
		decide(admin, id, "APPROVED").andExpect(status().isOk());
		login("closure@example.invalid", "motdepasse1").andExpect(status().isOk());
	}

	@Test
	void shouldRegisterAgainWithTheSameNumberAndEmail() throws Exception {
		String admin = token("admin@gmail.com", "admin123");
		int first = createdId(participant("motdepasse1"));
		close("participants", token("+22605686095", "motdepasse1"), "motdepasse1").andExpect(status().isNoContent());

		int second = createdId(participant("motdepasse2"));

		assertThat(second).isNotEqualTo(first);
		login("+22605686095", "motdepasse2").andExpect(status().isOk());
		login("again@example.invalid", "motdepasse2").andExpect(status().isOk());
		// L'ancien mot de passe ne mène qu'au compte résilié, qui ne peut plus reprendre le numéro.
		login("+22605686095", "motdepasse1").andExpect(status().isForbidden());
		decide(admin, first, "APPROVED").andExpect(status().isConflict());

		close("participants", token("+22605686095", "motdepasse2"), "motdepasse2").andExpect(status().isNoContent());
		decide(admin, first, "APPROVED").andExpect(status().isOk());
		login("+22605686095", "motdepasse1").andExpect(status().isOk());
	}

	@Test
	void shouldCloseCompanyAccount() throws Exception {
		String admin = token("admin@gmail.com", "admin123");
		createdId(mvc.perform(post("/api/recruiters")
				.header("Authorization", "Bearer " + admin)
				.contentType(MediaType.APPLICATION_JSON).content("""
				{"phone":"+22670000061","email":"closure-rh@example.invalid","companyName":"Closure Demo"}""")));
		String first = token("closure-rh@example.invalid", "password123");
		String company = JsonPath.read(mvc.perform(post("/api/auth/password")
				.header("Authorization", "Bearer " + first)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"currentPassword\":\"password123\",\"newPassword\":\"motdepasse2\"}"))
				.andExpect(status().isOk()).andReturn().getResponse().getContentAsString(), "$.accessToken");

		close("recruiters", company, "motdepasse2").andExpect(status().isNoContent());

		login("closure-rh@example.invalid", "motdepasse2").andExpect(status().isForbidden());
		login("Closure Demo", "motdepasse2").andExpect(status().isForbidden());

		// L'administrateur peut ouvrir un nouveau compte avec le même numéro, le même nom et le même e-mail.
		createdId(mvc.perform(post("/api/recruiters")
				.header("Authorization", "Bearer " + admin)
				.contentType(MediaType.APPLICATION_JSON).content("""
				{"phone":"+22670000061","email":"closure-rh@example.invalid","companyName":"Closure Demo"}""")));
		login("Closure Demo", "password123").andExpect(status().isOk());
	}

	private ResultActions participant(String password) throws Exception {
		return mvc.perform(post("/api/participants")
				.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
				.contentType(MediaType.APPLICATION_JSON).content("""
				{"phone":"+22605686095","email":"again@example.invalid","password":"%s",
				 "firstName":"Ali","lastName":"Sana"}""".formatted(password)));
	}

	private ResultActions close(String owner, String token, String password) throws Exception {
		return mvc.perform(post("/api/" + owner + "/me/closure")
				.header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"password\":\"%s\"}".formatted(password)));
	}

	private ResultActions decide(String token, int userId, String decision) throws Exception {
		return mvc.perform(patch("/api/admins/users/{id}/status", userId)
				.header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"status\":\"%s\"}".formatted(decision)));
	}

	private String token(String identifier, String password) throws Exception {
		return JsonPath.read(login(identifier, password).andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString(), "$.accessToken");
	}

	private ResultActions login(String identifier, String password) throws Exception {
		return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"identifier\":\"%s\",\"password\":\"%s\"}".formatted(identifier, password)));
	}

	private int createdId(ResultActions creation) throws Exception {
		return JsonPath.read(creation.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString(), "$.id");
	}
}
