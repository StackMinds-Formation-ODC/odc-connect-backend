package com.stackminds.odc_connect;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Scénario métier : inscription, connexion de l'administrateur, refus motivé, contrôle des accès. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Tag("integration")
class AdminFlowTest {

	@Autowired
	private MockMvc mvc;

	@Test
	void shouldLetOnlyAdminDecideOnPendingAccounts() throws Exception {
		String body = register().andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
		int id = JsonPath.read(body, "$.id");
		login("awa@example.invalid", "motdepasse1").andExpect(status().isForbidden());
		login("admin@gmail.com", "faux").andExpect(status().isUnauthorized());
		mvc.perform(get("/api/participants")).andExpect(status().isUnauthorized());

		String token = JsonPath.read(login("admin@gmail.com", "admin123")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.role").value("ADMIN"))
				.andReturn().getResponse().getContentAsString(), "$.accessToken");

		decide(token, id, "{\"status\":\"REJECTED\"}").andExpect(status().isBadRequest());
		decide(token, id, "{\"status\":\"REJECTED\",\"comment\":\"Dossier incomplet\"}")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("REJECTED"));
		decide(token, id, "{\"status\":\"APPROVED\"}").andExpect(status().isOk());

		String participant = JsonPath.read(login("awa@example.invalid", "motdepasse1")
				.andReturn().getResponse().getContentAsString(), "$.accessToken");
		mvc.perform(get("/api/participants").header("Authorization", "Bearer " + participant))
				.andExpect(status().isForbidden());

		me(participant).andExpect(status().isOk()).andExpect(jsonPath("$.email").value("awa@example.invalid"));
		me(token).andExpect(status().isForbidden());
		mvc.perform(get("/api/participants/me")).andExpect(status().isUnauthorized());
		decide(token, id, "{\"status\":\"SUSPENDED\"}").andExpect(status().isOk());
		me(participant).andExpect(status().isForbidden());
	}

	@Test
	void shouldAllowOnlyConfiguredOrigin() throws Exception {
		mvc.perform(options("/api/participants")
						.header("Origin", "http://localhost:4200")
						.header("Access-Control-Request-Method", "GET"))
				.andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
		mvc.perform(options("/api/participants")
						.header("Origin", "http://evil.example")
						.header("Access-Control-Request-Method", "GET"))
				.andExpect(status().isForbidden());
	}

	private ResultActions me(String token) throws Exception {
		return mvc.perform(get("/api/participants/me").header("Authorization", "Bearer " + token));
	}

	private ResultActions register() throws Exception {
		return mvc.perform(post("/api/participants").contentType(MediaType.APPLICATION_JSON).content("""
				{"phone":"+22677125360","email":"awa@example.invalid","password":"motdepasse1",
				 "matriculeOdc":"ODC-1","firstName":"Awa","lastName":"Sana"}"""));
	}

	private ResultActions login(String identifier, String password) throws Exception {
		return mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"identifier\":\"%s\",\"password\":\"%s\"}".formatted(identifier, password)));
	}

	private ResultActions decide(String token, int userId, String json) throws Exception {
		return mvc.perform(patch("/api/admins/users/{id}/status", userId)
				.header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.content(json));
	}
}
