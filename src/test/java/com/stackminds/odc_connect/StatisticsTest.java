package com.stackminds.odc_connect;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Chiffres de l'administration, comparés à la base. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Tag("integration")
class StatisticsTest {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void shouldCountWhatIsInTheDatabase() throws Exception {
		mvc.perform(get("/api/statistics").header("Authorization",
						"Bearer " + login("participant14@example.invalid", "participant123")))
				.andExpect(status().isForbidden());

		String body = mvc.perform(get("/api/statistics")
						.header("Authorization", "Bearer " + login("admin@gmail.com", "admin123")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.applicationsByStatus.length()").value(5))
				.andExpect(jsonPath("$.applicationsByMonth.length()").value(12))
				.andExpect(jsonPath("$.offersByType.length()").value(4))
				.andExpect(jsonPath("$.completion.length()").value(4))
				.andReturn().getResponse().getContentAsString();

		assertThat(number(body, "$.participants.vivier")).isEqualTo(count("select count(*) from vivier"));
		assertThat(number(body, "$.participants.registered"))
				.isEqualTo(count("select count(*) from participants where vivier_id is not null")).isPositive();
		assertThat(number(body, "$.participants.total")).isEqualTo(count("select count(*) from participants"));
		assertThat(number(body, "$.companies.total")).isEqualTo(count("select count(*) from recruiters"));
		assertThat(JsonPath.<java.util.List<Integer>>read(body, "$.completion[*].value").stream()
				.mapToInt(Integer::intValue).sum()).isEqualTo((int) count("select count(*) from participants"));
		assertThat(JsonPath.<java.util.List<Integer>>read(body, "$.applicationsByStatus[*].value").stream()
				.mapToInt(Integer::intValue).sum()).isEqualTo((int) count("select count(*) from applications"));
	}

	private long count(String sql) {
		return jdbc.queryForObject(sql, Long.class);
	}

	private static long number(String body, String path) {
		return JsonPath.<Number>read(body, path).longValue();
	}

	private String login(String identifier, String password) throws Exception {
		String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content("{\"identifier\":\"%s\",\"password\":\"%s\"}".formatted(identifier, password)))
				.andReturn().getResponse().getContentAsString();
		return JsonPath.read(body, "$.accessToken");
	}
}
