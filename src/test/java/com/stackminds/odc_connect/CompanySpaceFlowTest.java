package com.stackminds.odc_connect;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Scénario : profil, dépôt d'offre validé par l'admin, participants hors d'accès. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Tag("integration")
class CompanySpaceFlowTest {

	private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10, 0, 0, 0, 0};

	@Autowired
	private MockMvc mvc;

	@Test
	void shouldPublishCompanyOfferOnlyOnceValidatedByAdmin() throws Exception {
		String admin = login("admin@gmail.com", "admin123");
		String alpha = company(admin, "Alpha Test", "+22670000071");
		String beta = company(admin, "Beta Test", "+22670000072");
		String participant = login("participant01@example.invalid", "participant123");

		updateProfile(alpha);
		send(beta, HttpMethod.PUT, "/api/recruiters/me", """
				{"email":"contact@alpha.example.invalid","phone":"+22670000072"}""")
				.andExpect(status().isConflict());

		send(alpha, HttpMethod.POST, "/api/recruiters/me/offers", offer("CDI", "[]"))
				.andExpect(status().isBadRequest());
		send(alpha, HttpMethod.POST, "/api/recruiters/me/offers", offer("FREELANCE", "[\"Java\"]"))
				.andExpect(status().isBadRequest());
		int id = JsonPath.read(send(alpha, HttpMethod.POST, "/api/recruiters/me/offers",
				offer("CDI", "[\"Java\",\"java\",\"Angular\"]"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("PENDING_MODERATION"))
				.andExpect(jsonPath("$.skills.length()").value(2))
				.andReturn().getResponse().getContentAsString(), "$.id");
		String own = "/api/recruiters/me/offers/" + id;
		upload(alpha, own + "/poster").andExpect(status().isOk());
		published(participant).andExpect(jsonPath("$.content[*].id", not(hasItem(id))));

		// Une autre entreprise ne voit ni ne touche l'offre ; l'entreprise ne la publie pas elle-même.
		send(beta, HttpMethod.GET, "/api/recruiters/me/offers", null).andExpect(jsonPath("$.totalElements").value(0));
		send(beta, HttpMethod.PUT, own, offer("CDI", "[\"Java\"]")).andExpect(status().isNotFound());
		send(beta, HttpMethod.DELETE, own, null).andExpect(status().isNotFound());
		send(beta, HttpMethod.GET, own + "/poster", null).andExpect(status().isNotFound());
		send(alpha, HttpMethod.PATCH, "/api/offers/" + id + "/moderation", "{\"status\":\"PUBLISHED\"}")
				.andExpect(status().isForbidden());

		send(admin, HttpMethod.PATCH, "/api/offers/" + id + "/moderation",
				"{\"status\":\"PUBLISHED\",\"comment\":\"note interne\"}").andExpect(status().isOk());
		published(participant).andExpect(jsonPath("$.content[*].id", hasItem(id)))
				.andExpect(jsonPath("$.content[0].moderationComment").doesNotExist());
		send(participant, HttpMethod.GET, "/api/offers/published/" + id + "/poster", null).andExpect(status().isOk());

		// Toute modification renvoie l'offre en validation.
		send(alpha, HttpMethod.PUT, own, offer("CDI", "[\"Java\",\"SQL\"]"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("PENDING_MODERATION"))
				.andExpect(jsonPath("$.skills", contains("Java", "SQL")));
		published(participant).andExpect(jsonPath("$.content[*].id", not(hasItem(id))));
		send(participant, HttpMethod.GET, "/api/offers/published/" + id + "/poster", null)
				.andExpect(status().isNotFound());
		send(admin, HttpMethod.PATCH, "/api/offers/" + id + "/moderation",
				"{\"status\":\"REJECTED\",\"comment\":\"Salaire manquant\"}").andExpect(status().isOk());
		send(alpha, HttpMethod.GET, "/api/recruiters/me/offers", null)
				.andExpect(jsonPath("$.content[0].moderationComment").value("Salaire manquant"));
		send(alpha, HttpMethod.DELETE, own, null).andExpect(status().isNoContent());
	}

	@Test
	void shouldHideParticipantsFromCompanies() throws Exception {
		String admin = login("admin@gmail.com", "admin123");
		String company = company(admin, "Gamma Test", "+22670000073");
		int id = JsonPath.read(send(admin, HttpMethod.GET, "/api/participants", null)
				.andReturn().getResponse().getContentAsString(), "$.content[0].id");

		for (String url : new String[] {"/api/participants", "/api/participants/" + id, "/api/users/" + id,
				"/api/applications/participant/" + id, "/api/participant-skills"}) {
			send(company, HttpMethod.GET, url, null).andExpect(status().isForbidden());
		}
		// La route n'existe plus : la réponse ne contient aucune donnée.
		send(company, HttpMethod.GET, "/api/recruiters/me/participants", null).andExpect(jsonPath("$[0]").doesNotExist());
		send(company, HttpMethod.GET, "/api/offers/published", null).andExpect(status().isForbidden());

		upload(company, "/api/recruiters/me/logo").andExpect(status().isOk());
		send(company, HttpMethod.GET, "/api/recruiters/me/logo", null).andExpect(status().isOk());
	}

	private void updateProfile(String token) throws Exception {
		send(token, HttpMethod.PUT, "/api/recruiters/me", """
				{"email":"contact@alpha.example.invalid","phone":"+22670000071","website":"javascript:alert(1)"}""")
				.andExpect(status().isBadRequest());
		send(token, HttpMethod.PUT, "/api/recruiters/me", """
				{"email":"contact@alpha.example.invalid","phone":"+22670000071","sector":"Numérique",
				 "website":"https://alpha.example.invalid","companyName":"Orange Digital Center"}""")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.sector").value("Numérique"))
				.andExpect(jsonPath("$.companyName").value("Alpha Test"));
	}

	private String company(String admin, String name, String phone) throws Exception {
		send(admin, HttpMethod.POST, "/api/recruiters",
				"{\"phone\":\"%s\",\"companyName\":\"%s\"}".formatted(phone, name)).andExpect(status().isCreated());
		String temporary = login(name, "password123");
		return JsonPath.read(send(temporary, HttpMethod.POST, "/api/auth/password",
				"{\"currentPassword\":\"password123\",\"newPassword\":\"nouveau-secret\"}")
				.andReturn().getResponse().getContentAsString(), "$.accessToken");
	}

	private static String offer(String type, String skills) {
		return """
				{"title":"Développeur","description":"Mission","type":"%s","presenceType":"IN_PERSON",
				 "city":"Ouagadougou","deadline":"%s","skills":%s}"""
				.formatted(type, LocalDate.now().plusMonths(1), skills);
	}

	private String login(String identifier, String password) throws Exception {
		return JsonPath.read(send(null, HttpMethod.POST, "/api/auth/login",
				"{\"identifier\":\"%s\",\"password\":\"%s\"}".formatted(identifier, password))
				.andExpect(status().isOk()).andReturn().getResponse().getContentAsString(), "$.accessToken");
	}

	private ResultActions published(String token) throws Exception {
		return send(token, HttpMethod.GET, "/api/offers/published", null).andExpect(status().isOk());
	}

	private ResultActions upload(String token, String url) throws Exception {
		return mvc.perform(multipart(HttpMethod.PUT, url).file(new MockMultipartFile("file", PNG))
				.header("Authorization", "Bearer " + token));
	}

	private ResultActions send(String token, HttpMethod method, String url, String json) throws Exception {
		var builder = request(method, url);
		if (json != null) {
			builder.contentType(MediaType.APPLICATION_JSON).characterEncoding("UTF-8").content(json);
		}
		return mvc.perform(token == null ? builder : builder.header("Authorization", "Bearer " + token));
	}
}
