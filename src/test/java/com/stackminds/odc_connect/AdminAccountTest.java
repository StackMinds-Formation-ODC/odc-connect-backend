package com.stackminds.odc_connect;

import com.jayway.jsonpath.JsonPath;
import com.stackminds.odc_connect.service.AdminBootstrap;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** L'administrateur modifie son propre compte. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Tag("integration")
// Le test change l'e-mail de l'administrateur de démarrage, que les autres tests utilisent.
@DirtiesContext
class AdminAccountTest {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private AdminBootstrap bootstrap;

	@Test
	void shouldLetAdminEditOwnAccount() throws Exception {
		String admin = login("admin@gmail.com", "admin123", 200);
		send(admin, HttpMethod.PUT, "/api/admins/me", account("direction@odc.invalid", "+226 70"))
				.andExpect(status().isBadRequest());
		send(admin, HttpMethod.PUT, "/api/admins/me", account("participant14@example.invalid", "+22670000093"))
				.andExpect(status().isConflict());

		send(admin, HttpMethod.PUT, "/api/admins/me", account("direction@odc.invalid", "+22670000093"))
				.andExpect(status().isOk());
		send(admin, HttpMethod.GET, "/api/admins/me", null)
				.andExpect(jsonPath("$.firstName").value("Awa"))
				.andExpect(jsonPath("$.email").value("direction@odc.invalid"))
				.andExpect(jsonPath("$.phone").value("70000093"));

		// Au redémarrage, le compte de départ ne doit pas réapparaître.
		bootstrap.run(null);
		login("admin@gmail.com", "admin123", 401);
		login("direction@odc.invalid", "admin123", 200);

		String participant = login("participant14@example.invalid", "participant123", 200);
		send(participant, HttpMethod.GET, "/api/admins/me", null).andExpect(status().isForbidden());
	}

	private static String account(String email, String phone) {
		return """
				{"firstName":"Awa","lastName":"Sana","email":"%s","phone":"%s"}""".formatted(email, phone);
	}

	/** Renvoie le jeton quand la connexion doit réussir. */
	private String login(String identifier, String password, int expected) throws Exception {
		ResultActions result = send(null, HttpMethod.POST, "/api/auth/login",
				"{\"identifier\":\"%s\",\"password\":\"%s\"}".formatted(identifier, password))
				.andExpect(status().is(expected));
		return expected == 200
				? JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.accessToken")
				: null;
	}

	private ResultActions send(String token, HttpMethod method, String url, String json) throws Exception {
		var builder = request(method, url);
		if (json != null) {
			builder.contentType(MediaType.APPLICATION_JSON).characterEncoding("UTF-8").content(json);
		}
		return mvc.perform(token == null ? builder : builder.header("Authorization", "Bearer " + token));
	}
}
