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
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Scénario : un participant complète son profil, et lui seul peut le modifier. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "odc.files.directory=target/test-uploads")
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Tag("integration")
class ProfileFlowTest {

	private static final String ME = "/api/participants/me";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void shouldLetParticipantCompleteOwnProfile() throws Exception {
		String awa = participant("76985825", "awa@profil.invalid");
		String issa = participant("54365316", "issa@profil.invalid");
		// Toutes les informations comptent : 18 au total, dont 4 connues dès la création du compte.
		assertCompletion(awa, 4);

		send(awa, put(ME), """
				{"firstName":"Awa","lastName":"Sana","email":"awa@profil.invalid","job":"Développeuse",
				 "city":"Ouagadougou","centerOfInterest":["HISTORY","SPORT"],"whatsappPhone":"+226 60 00 00 00",
				 "githubUrl":"github.com/awa","linkedinUrl":""}""")
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.githubUrl").value("https://github.com/awa"))
				.andExpect(jsonPath("$.linkedinUrl").isEmpty());
		assertCompletion(awa, 9);
		send(awa, get(ME)).andExpect(jsonPath("$.centerOfInterest[0]").value("HISTORY"));
		// 3 centres d'intérêt au maximum, pris dans la liste.
		for (String refused : new String[] {"[\"SPORT\",\"CINEMA\",\"MUSIC\",\"DANCE\"]", "[\"PECHE\"]"}) {
			send(awa, put(ME), """
					{"firstName":"Awa","lastName":"Sana","email":"awa@profil.invalid","centerOfInterest":%s}"""
					.formatted(refused))
					.andExpect(status().isBadRequest());
		}
		send(awa, put(ME), """
				{"firstName":"Awa","lastName":"Sana","email":"awa@profil.invalid","githubUrl":"javascript:alert(1)"}""")
				.andExpect(status().isBadRequest());
		send(awa, put(ME), "{\"firstName\":\"Awa\",\"lastName\":\"Sana\",\"email\":\"issa@profil.invalid\"}")
				.andExpect(status().isConflict());

		int experience = add(awa, "experiences", """
				{"type":"INTERNSHIP","title":"Stage","organization":"Faso","startDate":"2026-08-01"}""");
		add(awa, "experiences", "{\"type\":\"EVENT\",\"title\":\"Conférence\",\"startDate\":\"2026-11-01\"}");
		add(awa, "formations", "{\"degree\":\"Ingénieur\",\"school\":\"EPO\",\"startYear\":2025,\"endYear\":2026}");
		add(awa, "projects", "{\"name\":\"ODC Connect\",\"technologies\":\"Angular\"}");
		add(awa, "languages", "{\"name\":\"Mooré\",\"level\":\"NATIVE\"}");
		int skill = add(awa, "skills", "{\"name\":\"Docker\",\"level\":3}");
		add(issa, "skills", "{\"name\":\"docker\",\"level\":1}");
		send(awa, post(ME + "/skills"), "{\"name\":\"DOCKER\",\"level\":2}").andExpect(status().isConflict());
		send(awa, post(ME + "/experiences"), """
				{"type":"JOB","title":"X","startDate":"2026-05-01","endDate":"2026-01-01"}""")
				.andExpect(status().isBadRequest());

		send(awa, get(ME + "/experiences")).andExpect(jsonPath("$.content[0].title").value("Conférence"))
				.andExpect(jsonPath("$.content[1].title").value("Stage"));
		send(awa, put(ME + "/skills/" + skill), "{\"name\":\"Docker\",\"level\":2}")
				.andExpect(jsonPath("$.level").value(2));

		// Les éléments d'un autre participant sont hors d'atteinte.
		assertCompletion(awa, 14);
		send(issa, get(ME + "/experiences")).andExpect(jsonPath("$.content").isEmpty());
		send(issa, delete(ME + "/experiences/" + experience)).andExpect(status().isNotFound());
		send(awa, delete(ME + "/experiences/" + experience)).andExpect(status().isNoContent());
		// Il reste une expérience : la liste compte toujours.
		assertCompletion(awa, 14);
		int language = add(awa, "languages", "{\"name\":\"Français\",\"level\":\"FLUENT\"}");
		send(awa, delete(ME + "/languages/" + language)).andExpect(status().isNoContent());
		send(awa, delete(ME + "/skills/" + skill)).andExpect(status().isNoContent());
		assertCompletion(awa, 13);
		add(awa, "skills", "{\"name\":\"Docker\",\"level\":2}");

		mvc.perform(get(ME + "/experiences")).andExpect(status().isUnauthorized());
		mvc.perform(put(ME).with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
				.contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isForbidden());

		byte[] pdf = "%PDF-1.7 contenu".getBytes();
		upload(awa, "cv", "<html>pas un pdf</html>".getBytes()).andExpect(status().isBadRequest());
		upload(awa, "cv", pdf).andExpect(status().isOk()).andExpect(jsonPath("$.cvPdfUrl").isNotEmpty());
		upload(awa, "photo", pdf).andExpect(status().isBadRequest());
		upload(awa, "photo", new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1}).andExpect(status().isOk());
		send(awa, get(ME + "/cv")).andExpect(status().isOk()).andExpect(content().bytes(pdf))
				.andExpect(content().contentType("application/pdf"));
		send(issa, get(ME + "/cv")).andExpect(status().isNotFound());
		send(awa, delete(ME + "/cv")).andExpect(jsonPath("$.cvPdfUrl").isEmpty());
		send(awa, get(ME + "/cv")).andExpect(status().isNotFound());
		assertCompletion(awa, 15);

		send(awa, put(ME), """
				{"firstName":"Awa","lastName":"Sana","email":"awa@profil.invalid","job":"Développeuse",
				 "city":"Ouagadougou","centerOfInterest":["HISTORY","SPORT"],"whatsappPhone":"+226 60 00 00 00",
				 "githubUrl":"github.com/awa","linkedinUrl":"linkedin.com/in/awa","bio":"Bonjour"}""");
		upload(awa, "cv", pdf);
		assertCompletion(awa, 18);

		jdbc.update("update users set status = 'SUSPENDED' where email = 'awa@profil.invalid'");
		send(awa, get(ME + "/skills")).andExpect(status().isForbidden());
		send(awa, post(ME + "/projects"), "{\"name\":\"Autre\"}").andExpect(status().isForbidden());
	}

	private void assertCompletion(String token, int filled) throws Exception {
		send(token, get(ME)).andExpect(jsonPath("$.completionScore").value(filled * 100 / 18));
	}

	/** Crée un compte et renvoie son jeton. */
	private String participant(String phone, String email) throws Exception {
		mvc.perform(post("/api/participants").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
				.contentType(MediaType.APPLICATION_JSON).content("""
						{"phone":"%s","email":"%s","password":"motdepasse1","firstName":"Awa","lastName":"Sana"}"""
						.formatted(phone, email)))
				.andExpect(status().isCreated());
		String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content("{\"identifier\":\"%s\",\"password\":\"motdepasse1\"}".formatted(email)))
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(body, "$.accessToken");
	}

	private int add(String token, String list, String json) throws Exception {
		String body = send(token, post(ME + "/" + list), json).andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(body, "$.id");
	}

	private ResultActions upload(String token, String kind, byte[] bytes) throws Exception {
		return mvc.perform(multipart(HttpMethod.PUT, ME + "/" + kind)
				.file(new MockMultipartFile("file", bytes))
				.header("Authorization", "Bearer " + token));
	}

	private ResultActions send(String token, MockHttpServletRequestBuilder request) throws Exception {
		return mvc.perform(request.header("Authorization", "Bearer " + token));
	}

	private ResultActions send(String token, MockHttpServletRequestBuilder request, String json) throws Exception {
		return send(token, request.contentType(MediaType.APPLICATION_JSON).content(json));
	}
}
