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

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Scénario métier : connexion directe, révocation et rétablissement d'accès, contrôle des droits. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Tag("integration")
class AdminFlowTest {

	@Autowired
	private MockMvc mvc;

	@Test
	void shouldLetOnlyAdminRevokeAccess() throws Exception {
		int id = createdId(register());
		login("admin@gmail.com", "faux").andExpect(status().isUnauthorized());
		mvc.perform(get("/api/participants")).andExpect(status().isUnauthorized());

		String token = JsonPath.read(login("admin@gmail.com", "admin123")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.role").value("ADMIN"))
				.andReturn().getResponse().getContentAsString(), "$.accessToken");

		int recruiterId = createdId(registerRecruiter(token));
		decide(token, recruiterId, "{\"status\":\"SUSPENDED\"}").andExpect(status().isOk());
		login("rh@example.invalid", "password123").andExpect(status().isForbidden());
		// Il n'y a ni refus ni mise en attente.
		decide(token, recruiterId, "{\"status\":\"REJECTED\",\"comment\":\"Dossier incomplet\"}")
				.andExpect(status().isBadRequest());
		decide(token, recruiterId, "{\"status\":\"PENDING\"}").andExpect(status().isBadRequest());
		decide(token, recruiterId, "{\"status\":\"APPROVED\"}").andExpect(status().isOk());
		login("rh@example.invalid", "password123").andExpect(status().isOk());

		String participant = JsonPath.read(login("awa@example.invalid", "motdepasse1")
				.andReturn().getResponse().getContentAsString(), "$.accessToken");
		mvc.perform(get("/api/participants").header("Authorization", "Bearer " + participant))
				.andExpect(status().isForbidden());

		me(participant).andExpect(status().isOk()).andExpect(jsonPath("$.email").value("awa@example.invalid"));
		me(token).andExpect(status().isForbidden());
		mvc.perform(get("/api/participants/me")).andExpect(status().isUnauthorized());
		decide(token, id, "{\"status\":\"SUSPENDED\"}").andExpect(status().isOk());
		me(participant).andExpect(status().isForbidden());
		login("awa@example.invalid", "motdepasse1").andExpect(status().isForbidden());
		decide(token, id, "{\"status\":\"APPROVED\"}").andExpect(status().isOk());
		me(participant).andExpect(status().isOk());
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
		// Création directe réservée à l'administration ; le parcours public est couvert par RegistrationFlowTest.
		return mvc.perform(post("/api/participants")
				.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
				.contentType(MediaType.APPLICATION_JSON).content("""
				{"phone":"+22677125360","email":"awa@example.invalid","password":"motdepasse1",
				 "odcRegistrationNumber":"ODC-1","firstName":"Awa","lastName":"Sana"}"""));
	}

	private ResultActions registerRecruiter(String adminToken) throws Exception {
		return mvc.perform(post("/api/recruiters")
				.header("Authorization", "Bearer " + adminToken)
				.contentType(MediaType.APPLICATION_JSON).content("""
				{"phone":"+22670000001","email":"rh@example.invalid","companyName":"Demo"}"""));
	}

	private int createdId(ResultActions creation) throws Exception {
		return JsonPath.read(creation.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString(), "$.id");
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
