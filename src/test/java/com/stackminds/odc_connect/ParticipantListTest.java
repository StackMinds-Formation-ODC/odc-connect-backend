package com.stackminds.odc_connect;

import com.jayway.jsonpath.JsonPath;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Liste paginée des participants : découpage, recherche, compteurs et droits. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Tag("integration")
class ParticipantListTest {

	@Autowired
	private MockMvc mvc;

	@Test
	void shouldPageParticipantsByTwentyInRegistrationOrder() throws Exception {
		String first = body(list("/api/participants"));
		int total = JsonPath.read(first, "$.totalElements");
		assertThat(total).isGreaterThan(20);
		list("/api/participants")
				.andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.size").value(20))
				.andExpect(jsonPath("$.totalPages").value((total + 19) / 20))
				.andExpect(jsonPath("$.content", hasSize(20)));

		List<Integer> ids = JsonPath.read(first, "$.content[*].id");
		List<Integer> next = JsonPath.read(body(list("/api/participants?page=1")), "$.content[*].id");
		assertThat(ids).isSorted();
		assertThat(next).hasSize(Math.min(20, total - 20)).allMatch(id -> id > ids.getLast());
		// Ni taille démesurée ni tri choisi par le client.
		list("/api/participants?size=5000&sort=password_hash").andExpect(jsonPath("$.size").value(100));
	}

	@Test
	void shouldSearchByFullNameOrPhoneAcrossAllPages() throws Exception {
		list("/api/participants?search=sandrine zer")
				.andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.content[0].lastName").value("Zerbo"));
		list("/api/participants?search=65924417").andExpect(jsonPath("$.content[0].lastName").value("Zerbo"));
		list("/api/participants?search=%25").andExpect(jsonPath("$.totalElements").value(0));
	}

	@Test
	void shouldCountAllParticipantsForAdminsOnly() throws Exception {
		int total = JsonPath.read(body(list("/api/participants")), "$.totalElements");
		String stats = body(list("/api/participants/stats"));
		int active = JsonPath.read(stats, "$.active");
		int revoked = JsonPath.read(stats, "$.revoked");
		assertThat((int) JsonPath.read(stats, "$.total")).isEqualTo(total).isEqualTo(active + revoked);
		assertThat(revoked).isPositive();

		mvc.perform(get("/api/participants/stats").with(jwt().authorities(
						new SimpleGrantedAuthority("ROLE_PARTICIPANT"))))
				.andExpect(status().isForbidden());
	}

	private ResultActions list(String url) throws Exception {
		return mvc.perform(get(url).with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
				.andExpect(status().isOk());
	}

	private String body(ResultActions result) throws Exception {
		return result.andReturn().getResponse().getContentAsString();
	}
}
