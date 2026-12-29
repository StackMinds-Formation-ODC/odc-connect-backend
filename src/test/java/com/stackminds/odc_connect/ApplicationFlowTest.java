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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Scénario : règle des 50 %, candidature, et profil réservé à l'entreprise qui l'a reçue. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Tag("integration")
class ApplicationFlowTest {

	private static final String MINE = "/api/participants/me/applications";
	private static final String RECEIVED = "/api/recruiters/me/applications";

	@Autowired
	private MockMvc mvc;

	@Test
	void shouldShowCandidateProfileOnlyToTheCompanyAppliedTo() throws Exception {
		String admin = login("admin@gmail.com", "admin123");
		String alpha = company(admin, "Delta Test", "+22670000081");
		String beta = company(admin, "Epsilon Test", "+22670000082");
		String participant = login("participant11@example.invalid", "participant123");
		int offer = publishedOffer(admin, alpha);
		String application = "{\"offerId\":%d,\"coverLetter\":\"Motivé\"}".formatted(offer);

		// Profil sous les 50 % (8 informations sur 18), puis à 50 % tout juste.
		profile(participant, "");
		send(participant, HttpMethod.POST, MINE, application).andExpect(status().isForbidden());
		profile(participant, "+22670000083");
		send(participant, HttpMethod.POST, MINE, application)
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("SENT"))
				.andExpect(jsonPath("$.companyName").value("Delta Test"));
		// Annulation avant la date limite : la candidature disparaît et l'offre reste ouverte au participant.
		int cancelled = JsonPath.read(body(send(participant, HttpMethod.GET, MINE, null)
				.andExpect(jsonPath("$.content[0].cancellable").value(true))), "$.content[0].id");
		send(alpha, HttpMethod.DELETE, MINE + "/" + cancelled, null).andExpect(status().isForbidden());
		send(participant, HttpMethod.DELETE, MINE + "/" + cancelled, null).andExpect(status().isNoContent());
		send(participant, HttpMethod.GET, MINE, null).andExpect(jsonPath("$.totalElements").value(0));
		send(participant, HttpMethod.POST, MINE, application).andExpect(status().isCreated());
		send(participant, HttpMethod.POST, MINE, application).andExpect(status().isConflict());
		send(participant, HttpMethod.GET, MINE, null).andExpect(jsonPath("$.totalElements").value(1));
		send(participant, HttpMethod.GET, MINE + "/stats", null)
				.andExpect(jsonPath("$.total").value(1))
				.andExpect(jsonPath("$.accepted").value(0));
		send(participant, HttpMethod.GET, "/api/offers/published?search=delta te", null)
				.andExpect(jsonPath("$.content[0].id").value(offer))
				.andExpect(jsonPath("$.content[0].application.status").value("SENT"));
		send(participant, HttpMethod.GET, RECEIVED, null).andExpect(status().isForbidden());
		send(alpha, HttpMethod.GET, MINE, null).andExpect(status().isForbidden());

		int id = JsonPath.read(body(send(alpha, HttpMethod.GET, RECEIVED, null)
				.andExpect(jsonPath("$.content[0].status").value("SENT"))), "$.content[0].id");
		String received = RECEIVED + "/" + id;

		// Le participant relit sa candidature et l'offre ; personne d'autre n'y accède par cette route.
		String detail = MINE + "/" + id;
		send(participant, HttpMethod.GET, detail, null)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.application.coverLetter").value("Motivé"))
				.andExpect(jsonPath("$.offer.description").value("Mission"))
				.andExpect(jsonPath("$.offer.skills[0]").value("Java"))
				.andExpect(jsonPath("$.offer.moderatedById").doesNotExist());
		send(login("participant12@example.invalid", "participant123"), HttpMethod.GET, detail, null)
				.andExpect(status().isNotFound());
		send(alpha, HttpMethod.GET, detail, null).andExpect(status().isForbidden());

		// Une autre entreprise ne voit ni la candidature, ni le profil, ni les fichiers.
		send(beta, HttpMethod.GET, RECEIVED, null).andExpect(jsonPath("$.totalElements").value(0));
		send(beta, HttpMethod.GET, received, null).andExpect(status().isNotFound());
		send(beta, HttpMethod.GET, received + "/cv", null).andExpect(status().isNotFound());
		send(beta, HttpMethod.GET, received + "/photo", null).andExpect(status().isNotFound());
		send(beta, HttpMethod.PATCH, received + "/status", "{\"status\":\"REJECTED\"}")
				.andExpect(status().isNotFound());

		send(alpha, HttpMethod.GET, received, null)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.application.status").value("VIEWED"))
				.andExpect(jsonPath("$.contacts.email").value("participant11@example.invalid"))
				.andExpect(jsonPath("$.coverLetter").value("Motivé"));
		send(alpha, HttpMethod.PATCH, received + "/status", "{\"status\":\"SHORTLISTED\"}").andExpect(status().isOk());
		send(alpha, HttpMethod.PATCH, received + "/status", "{\"status\":\"SENT\"}").andExpect(status().isBadRequest());
		// Liste restreinte et convocation, que le participant lit dans son espace.
		send(alpha, HttpMethod.GET, RECEIVED + "?status=SHORTLISTED", null)
				.andExpect(jsonPath("$.totalElements").value(1));
		send(alpha, HttpMethod.GET, RECEIVED + "?status=REJECTED", null)
				.andExpect(jsonPath("$.totalElements").value(0));
		String interview = "{\"at\":\"%s\",\"location\":\"Siège ODC\",\"message\":\"Apportez votre CV\"}";
		String soon = interview.formatted(LocalDate.now().plusDays(3).atTime(10, 0));
		send(alpha, HttpMethod.PUT, received + "/interview",
				interview.formatted(LocalDate.now().minusDays(1).atTime(10, 0))).andExpect(status().isBadRequest());
		send(beta, HttpMethod.PUT, received + "/interview", soon).andExpect(status().isNotFound());
		send(participant, HttpMethod.PUT, received + "/interview", soon).andExpect(status().isForbidden());
		send(alpha, HttpMethod.PUT, received + "/interview", soon)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("SHORTLISTED"))
				.andExpect(jsonPath("$.interview.location").value("Siège ODC"));
		send(participant, HttpMethod.GET, detail, null)
				.andExpect(jsonPath("$.application.interview.message").value("Apportez votre CV"));
		send(alpha, HttpMethod.DELETE, received + "/interview", null)
				.andExpect(jsonPath("$.status").value("SHORTLISTED"))
				.andExpect(jsonPath("$.interview").isEmpty());
		// Un refus annule l'entretien et interdit d'en fixer un autre.
		send(alpha, HttpMethod.PUT, received + "/interview", soon).andExpect(status().isOk());
		send(alpha, HttpMethod.PATCH, received + "/status", "{\"status\":\"REJECTED\"}")
				.andExpect(jsonPath("$.interview").isEmpty());
		send(alpha, HttpMethod.PUT, received + "/interview", soon).andExpect(status().isBadRequest());
		send(participant, HttpMethod.DELETE, detail, null).andExpect(status().isBadRequest());

		send(alpha, HttpMethod.PATCH, received + "/status", "{\"status\":\"APPROVED\"}").andExpect(status().isOk());
		send(participant, HttpMethod.GET, MINE, null).andExpect(jsonPath("$.content[0].status").value("APPROVED"));
		send(participant, HttpMethod.GET, MINE + "/stats", null).andExpect(jsonPath("$.accepted").value(1));
		send(alpha, HttpMethod.DELETE, "/api/recruiters/me/offers/" + offer, null).andExpect(status().isBadRequest());

		// Offre modifiée, donc à revalider : la candidature reste lisible, pas le nouveau contenu.
		send(alpha, HttpMethod.PUT, "/api/recruiters/me/offers/" + offer, """
				{"title":"Développeur","description":"Non relu","type":"CDI","presenceType":"IN_PERSON",
				 "city":"Ouagadougou","deadline":"%s","skills":["Java"]}""".formatted(LocalDate.now().plusMonths(1)))
				.andExpect(status().isOk());
		send(participant, HttpMethod.GET, detail, null)
				.andExpect(jsonPath("$.application.status").value("APPROVED"))
				.andExpect(jsonPath("$.offer").doesNotExist());
		send(participant, HttpMethod.GET, detail + "/poster", null).andExpect(status().isNotFound());

		// L'administrateur consulte toutes les candidatures, les autres rôles non.
		send(admin, HttpMethod.GET, "/api/applications?search=delta te", null)
				.andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.content[0].participantName").value("Hervé Somé"))
				.andExpect(jsonPath("$.content[0].companyName").value("Delta Test"))
				.andExpect(jsonPath("$.content[0].status").value("APPROVED"))
				.andExpect(jsonPath("$.content[0].coverLetter").value("Motivé"));
		send(admin, HttpMethod.GET, "/api/applications?search=delta&status=APPROVED", null)
				.andExpect(jsonPath("$.totalElements").value(1));
		send(admin, HttpMethod.GET, "/api/applications?search=delta&status=REJECTED", null)
				.andExpect(jsonPath("$.totalElements").value(0));
		send(participant, HttpMethod.GET, "/api/applications", null).andExpect(status().isForbidden());
		send(alpha, HttpMethod.GET, "/api/applications", null).andExpect(status().isForbidden());

		// Compte suspendu : le profil n'est plus communiqué.
		int participantId = JsonPath.read(body(send(participant, HttpMethod.GET, "/api/participants/me", null)), "$.id");
		accountStatus(admin, participantId, "SUSPENDED");
		send(alpha, HttpMethod.GET, RECEIVED, null).andExpect(jsonPath("$.totalElements").value(0));
		send(alpha, HttpMethod.GET, received, null).andExpect(status().isNotFound());
		accountStatus(admin, participantId, "APPROVED");
	}

	private void profile(String token, String whatsapp) throws Exception {
		send(token, HttpMethod.PUT, "/api/participants/me", """
				{"firstName":"Hervé","lastName":"Somé","email":"participant11@example.invalid","bio":"Apprenant",
				 "job":"Développeur","city":"Ouagadougou","whatsappPhone":"%s"}""".formatted(whatsapp))
				.andExpect(status().isOk());
	}

	private int publishedOffer(String admin, String company) throws Exception {
		int id = JsonPath.read(body(send(company, HttpMethod.POST, "/api/recruiters/me/offers", """
				{"title":"Développeur","description":"Mission","type":"CDI","presenceType":"IN_PERSON",
				 "city":"Ouagadougou","deadline":"%s","skills":["Java"]}""".formatted(LocalDate.now().plusMonths(1)))
				.andExpect(status().isCreated())), "$.id");
		send(admin, HttpMethod.PATCH, "/api/offers/" + id + "/moderation", "{\"status\":\"PUBLISHED\"}")
				.andExpect(status().isOk());
		return id;
	}

	private void accountStatus(String admin, int userId, String value) throws Exception {
		send(admin, HttpMethod.PATCH, "/api/admins/users/" + userId + "/status",
				"{\"status\":\"%s\"}".formatted(value)).andExpect(status().isOk());
	}

	private String company(String admin, String name, String phone) throws Exception {
		// Pas d'adresse @gmail.com : VivierFlowTest compte les partenaires de démo à cette adresse.
		send(admin, HttpMethod.POST, "/api/recruiters", """
				{"phone":"%s","companyName":"%s","email":"%s@candidature.invalid"}"""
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
