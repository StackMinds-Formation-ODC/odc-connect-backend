package com.stackminds.odc_connect;

import com.jayway.jsonpath.JsonPath;
import com.stackminds.odc_connect.service.OfferExpiryService;
import java.time.LocalDate;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Retrait d'une offre publiée : par l'administrateur, ou tout seul après la date limite. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Tag("integration")
class OfferPublicationTest {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private OfferExpiryService expiry;

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void shouldUnpublishAndExpireOffers() throws Exception {
		String admin = login("admin@gmail.com", "admin123");
		String company = company(admin, "Publication Test", "+22670000092");
		String participant = login("participant14@example.invalid", "participant123");
		String seen = "/api/offers/published?search=publication test";
		int id = JsonPath.read(body(send(company, HttpMethod.POST, "/api/recruiters/me/offers", """
				{"title":"Développeur","description":"Mission","type":"CDI","presenceType":"IN_PERSON",
				 "city":"Ouagadougou","deadline":"%s","skills":["Java"]}""".formatted(LocalDate.now().plusMonths(1)))
				.andExpect(status().isCreated())), "$.id");
		String offer = "/api/offers/" + id;

		// Une offre qui n'est pas publiée ne se dépublie pas, et seul l'administrateur le peut.
		send(admin, HttpMethod.POST, offer + "/unpublish", null).andExpect(status().isBadRequest());
		publish(admin, offer);
		send(company, HttpMethod.POST, offer + "/unpublish", null).andExpect(status().isForbidden());
		send(participant, HttpMethod.GET, seen, null).andExpect(jsonPath("$.totalElements").value(1));

		send(admin, HttpMethod.POST, offer + "/unpublish", null)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("PENDING_MODERATION"));
		send(participant, HttpMethod.GET, seen, null).andExpect(jsonPath("$.totalElements").value(0));

		// Date limite aujourd'hui : encore en ligne. Hier : retirée.
		publish(admin, offer);
		deadline(id, LocalDate.now());
		expiry.expireOverdueOffers();
		send(admin, HttpMethod.GET, offer, null).andExpect(jsonPath("$.status").value("PUBLISHED"));
		deadline(id, LocalDate.now().minusDays(1));
		expiry.expireOverdueOffers();
		send(admin, HttpMethod.GET, offer, null).andExpect(jsonPath("$.status").value("EXPIRED"));
		send(participant, HttpMethod.GET, seen, null).andExpect(jsonPath("$.totalElements").value(0));
		send(admin, HttpMethod.POST, offer + "/unpublish", null).andExpect(status().isBadRequest());
	}

	private void deadline(int id, LocalDate date) {
		jdbc.update("update offers set deadline = ? where id = ?", date, id);
	}

	private void publish(String admin, String offer) throws Exception {
		send(admin, HttpMethod.PATCH, offer + "/moderation", "{\"status\":\"PUBLISHED\"}")
				.andExpect(status().isOk());
	}

	private String company(String admin, String name, String phone) throws Exception {
		// Pas d'adresse @gmail.com : VivierFlowTest compte les partenaires de démo à cette adresse.
		send(admin, HttpMethod.POST, "/api/recruiters", """
				{"phone":"%s","companyName":"%s","email":"%s@publication.invalid"}"""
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
