package com.stackminds.odc_connect;

import com.jayway.jsonpath.JsonPath;
import java.time.LocalDate;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Toutes les listes sont servies par pages de 20. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Tag("integration")
class ListPaginationTest {

	@Autowired
	private MockMvc mvc;

	@Test
	void shouldServeEveryAdminListAsPagesOfTwenty() throws Exception {
		String admin = login("admin@gmail.com", "admin123");
		int me = JsonPath.read(body(ok(admin, "/api/admins")), "$.content[0].id");

		for (String url : new String[] {"/api/users", "/api/admins", "/api/recruiters", "/api/roles",
				"/api/permissions", "/api/skills", "/api/offers", "/api/participants", "/api/applications",
				"/api/user-roles?userId=" + me}) {
			ok(admin, url)
					.andExpect(jsonPath("$.size").value(20))
					.andExpect(jsonPath("$.page").value(0))
					.andExpect(jsonPath("$.content").isArray())
					.andExpect(jsonPath("$.totalElements").isNumber());
		}
		// Le référentiel (avec catégorie) passe avant la saisie libre.
		ok(admin, "/api/skills").andExpect(jsonPath("$.content", hasSize(20)))
				.andExpect(jsonPath("$.content[0].category").isNotEmpty());
		ok(admin, "/api/skills?size=5000").andExpect(jsonPath("$.size").value(100));
	}

	@Test
	void shouldPageAndFilterOffersAndCountThem() throws Exception {
		String admin = login("admin@gmail.com", "admin123");
		String company = company(admin, "Pages Test", "+22670000091");
		int published = 0;
		for (int i = 1; i <= 22; i++) {
			published = offer(company, "Poste paginé " + i);
		}
		send(admin, HttpMethod.PATCH, "/api/offers/" + published + "/moderation", "{\"status\":\"PUBLISHED\"}")
				.andExpect(status().isOk());

		ok(company, "/api/recruiters/me/offers")
				.andExpect(jsonPath("$.content", hasSize(20)))
				.andExpect(jsonPath("$.content[0].id").value(published))
				.andExpect(jsonPath("$.totalPages").value(2));
		ok(company, "/api/recruiters/me/offers?page=1").andExpect(jsonPath("$.content", hasSize(2)));
		ok(company, "/api/recruiters/me/offers/stats")
				.andExpect(jsonPath("$.total").value(22))
				.andExpect(jsonPath("$.published").value(1))
				.andExpect(jsonPath("$.pending").value(21))
				.andExpect(jsonPath("$.rejected").value(0));

		int recruiter = JsonPath.read(body(ok(company, "/api/recruiters/me")), "$.id");
		String all = "/api/offers?recruiterId=" + recruiter;
		ok(admin, all).andExpect(jsonPath("$.totalElements").value(22));
		ok(admin, all + "&status=PUBLISHED").andExpect(jsonPath("$.totalElements").value(1));
		ok(admin, all + "&status=PENDING_MODERATION").andExpect(jsonPath("$.totalElements").value(21));
		ok(admin, all + "&status=EXPIRED").andExpect(jsonPath("$.totalElements").value(0));

		String participant = login("participant12@example.invalid", "participant123");
		String search = "/api/offers/published?search=pages test";
		ok(participant, search)
				.andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.content[0].application").doesNotExist());
		ok(participant, search + "&type=CDI").andExpect(jsonPath("$.totalElements").value(1));
		ok(participant, search + "&type=STAGE").andExpect(jsonPath("$.totalElements").value(0));
		ok(participant, "/api/offers/published?search=paginé 22").andExpect(jsonPath("$.totalElements").value(1));
		ok(participant, "/api/offers/published?search=télétrav")
				.andExpect(jsonPath("$.content[0].id").value(published));
		ok(participant, "/api/offers/published?search=%25").andExpect(jsonPath("$.totalElements").value(0));
	}

	@Test
	void shouldPageProfileListsInTheirDisplayOrder() throws Exception {
		String participant = login("participant13@example.invalid", "participant123");
		String projects = "/api/participants/me/projects";
		for (int i = 1; i <= 21; i++) {
			send(participant, HttpMethod.POST, projects, "{\"name\":\"Projet %d\"}".formatted(i))
					.andExpect(status().isCreated());
		}
		ok(participant, projects)
				.andExpect(jsonPath("$.content", hasSize(20)))
				.andExpect(jsonPath("$.content[0].name").value("Projet 1"))
				.andExpect(jsonPath("$.totalPages").value(2));
		ok(participant, projects + "?page=1").andExpect(jsonPath("$.content[0].name").value("Projet 21"));

		for (String list : new String[] {"skills", "experiences", "formations", "languages"}) {
			ok(participant, "/api/participants/me/" + list).andExpect(jsonPath("$.size").value(20));
		}
		ok(participant, "/api/participants/me/applications").andExpect(jsonPath("$.size").value(20));
	}

	private int offer(String company, String title) throws Exception {
		return JsonPath.read(body(send(company, HttpMethod.POST, "/api/recruiters/me/offers", """
				{"title":"%s","description":"Mission","type":"CDI","presenceType":"REMOTE_WORK",
				 "city":"Ouagadougou","deadline":"%s","skills":["Java"]}"""
				.formatted(title, LocalDate.now().plusMonths(1))).andExpect(status().isCreated())), "$.id");
	}

	private String company(String admin, String name, String phone) throws Exception {
		// Pas d'adresse @gmail.com : VivierFlowTest compte les partenaires de démo à cette adresse.
		send(admin, HttpMethod.POST, "/api/recruiters", """
				{"phone":"%s","companyName":"%s","email":"%s@pages.invalid"}"""
				.formatted(phone, name, phone.substring(1))).andExpect(status().isCreated());
		String temporary = login(name, "password123");
		return JsonPath.read(body(send(temporary, HttpMethod.POST, "/api/auth/password",
				"{\"currentPassword\":\"password123\",\"newPassword\":\"nouveau-secret\"}")), "$.accessToken");
	}

	private String login(String identifier, String password) throws Exception {
		return JsonPath.read(body(send(null, HttpMethod.POST, "/api/auth/login",
				"{\"identifier\":\"%s\",\"password\":\"%s\"}".formatted(identifier, password))
				.andExpect(status().isOk())), "$.accessToken");
	}

	private ResultActions ok(String token, String url) throws Exception {
		return send(token, HttpMethod.GET, url, null).andExpect(status().isOk());
	}

	private static String body(ResultActions result) throws Exception {
		return result.andReturn().getResponse().getContentAsString();
	}

	private ResultActions send(String token, HttpMethod method, String url, String json) throws Exception {
		var builder = request(method, url);
		if (json != null) {
			builder.contentType(MediaType.APPLICATION_JSON).characterEncoding("UTF-8").content(json);
		}
		return mvc.perform(token == null ? builder : builder.header("Authorization", "Bearer " + token));
	}
}
