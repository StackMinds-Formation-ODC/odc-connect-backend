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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Scénario : compte entreprise créé par l'admin, mot de passe par défaut à changer avant tout accès. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Tag("integration")
class CompanyFlowTest {

	private static final String COMPANY = """
			{"phone":"+22670000099","companyName":"Société Étoile"}""";

	@Autowired
	private MockMvc mvc;

	@Test
	void shouldForcePasswordChangeOnAccountCreatedByAdmin() throws Exception {
		send(null, "/api/recruiters", COMPANY).andExpect(status().isUnauthorized());
		String admin = token(login("admin@gmail.com", "admin123"));
		send(admin, "/api/recruiters", COMPANY).andExpect(status().isCreated())
				.andExpect(jsonPath("$.email").value("societeetoile@gmail.com"))
				.andExpect(jsonPath("$.status").value("APPROVED"))
				.andExpect(jsonPath("$.mustChangePassword").value(true));
		send(admin, "/api/recruiters", """
				{"phone":"+22670000098","companyName":"société étoile","email":"autre@example.invalid"}""")
				.andExpect(status().isConflict());

		login("societeetoile@gmail.com", "password123").andExpect(status().isOk());
		String temporary = token(login("société étoile", "password123")
				.andExpect(jsonPath("$.role").value("RECRUITER"))
				.andExpect(jsonPath("$.mustChangePassword").value(true)));
		me(temporary).andExpect(status().isForbidden());
		send(temporary, "/api/recruiters", COMPANY).andExpect(status().isForbidden());

		change(temporary, "faux-mot-de-passe", "nouveau-secret").andExpect(status().isBadRequest());
		change(temporary, "password123", "password123").andExpect(status().isBadRequest());
		change(temporary, "password123", "court").andExpect(status().isBadRequest());
		String full = token(change(temporary, "password123", "nouveau-secret")
				.andExpect(jsonPath("$.mustChangePassword").value(false)));

		me(full).andExpect(status().isOk()).andExpect(jsonPath("$.companyName").value("Société Étoile"));
		login("Société Étoile", "password123").andExpect(status().isUnauthorized());
		login("Société Étoile", "nouveau-secret").andExpect(jsonPath("$.mustChangePassword").value(false));
	}

	private ResultActions login(String identifier, String password) throws Exception {
		return send(null, "/api/auth/login",
				"{\"identifier\":\"%s\",\"password\":\"%s\"}".formatted(identifier, password));
	}

	private ResultActions change(String token, String current, String next) throws Exception {
		return send(token, "/api/auth/password",
				"{\"currentPassword\":\"%s\",\"newPassword\":\"%s\"}".formatted(current, next));
	}

	private ResultActions me(String token) throws Exception {
		return mvc.perform(get("/api/recruiters/me").header("Authorization", "Bearer " + token));
	}

	private ResultActions send(String token, String url, String json) throws Exception {
		var request = post(url).contentType(MediaType.APPLICATION_JSON).characterEncoding("UTF-8").content(json);
		return mvc.perform(token == null ? request : request.header("Authorization", "Bearer " + token));
	}

	private String token(ResultActions result) throws Exception {
		return JsonPath.read(result.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString(), "$.accessToken");
	}
}
