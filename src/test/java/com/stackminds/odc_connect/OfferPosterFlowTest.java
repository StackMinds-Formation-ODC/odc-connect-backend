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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Scénario : une offre naît sans affiche, en reçoit une, puis revient à l'affiche par défaut. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "odc.files.directory=target/test-uploads")
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Tag("integration")
class OfferPosterFlowTest {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void shouldManageOfferPoster() throws Exception {
		String login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content("{\"identifier\":\"admin@gmail.com\",\"password\":\"admin123\"}"))
				.andReturn().getResponse().getContentAsString();
		String admin = JsonPath.read(login, "$.accessToken");
		Long recruiter = jdbc.queryForObject("select min(id) from recruiters", Long.class);

		String created = send(admin, post("/api/offers?recruiterId=" + recruiter)
				.contentType(MediaType.APPLICATION_JSON).content("""
						{"title":"Développeur mobile","description":"Poste","type":"CDD","presenceType":"IN_PERSON",
						 "city":"Ouagadougou","deadline":"2099-01-01"}"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.posterUrl").isEmpty())
				.andReturn().getResponse().getContentAsString();
		String offer = "/api/offers/" + JsonPath.<Integer>read(created, "$.id");
		send(admin, get(offer + "/poster")).andExpect(status().isNotFound());

		upload(admin, offer, "%PDF-1.7".getBytes()).andExpect(status().isBadRequest());

		// Une offre publiée repasse en modération quand son affiche change.
		jdbc.update("update offers set status = 'PUBLISHED'");
		byte[] png = {(byte) 0x89, 'P', 'N', 'G', 1};
		upload(admin, offer, png).andExpect(status().isOk())
				.andExpect(jsonPath("$.posterUrl").isNotEmpty())
				.andExpect(jsonPath("$.status").value("PENDING_MODERATION"));
		send(admin, get(offer + "/poster")).andExpect(status().isOk())
				.andExpect(content().contentType("image/png"))
				.andExpect(content().bytes(png));

		send(admin, delete(offer + "/poster")).andExpect(jsonPath("$.posterUrl").isEmpty());
		send(admin, get(offer + "/poster")).andExpect(status().isNotFound());
		send(admin, delete(offer)).andExpect(status().isNoContent());
	}

	private ResultActions upload(String token, String offer, byte[] bytes) throws Exception {
		return send(token, multipart(HttpMethod.PUT, offer + "/poster").file(new MockMultipartFile("file", bytes)));
	}

	private ResultActions send(String token, MockHttpServletRequestBuilder request) throws Exception {
		return mvc.perform(request.header("Authorization", "Bearer " + token));
	}

	private ResultActions send(String token,
			org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder request)
			throws Exception {
		return mvc.perform(request.header("Authorization", "Bearer " + token));
	}
}
