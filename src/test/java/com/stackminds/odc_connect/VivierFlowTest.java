package com.stackminds.odc_connect;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Scénario : inscription réservée au vivier, un compte par numéro, rejeu du seed sans doublon. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Tag("integration")
class VivierFlowTest {

	private static final String PARTNERS = "select count(*) from recruiters r join users u on u.id = r.id "
			+ "where u.courriel like 'contact@%.example.invalid' and r.est_approuve";

	private static final String DEMO_LINKED = "select count(*) from participants p join users u on u.id = p.id "
			+ "where u.courriel like 'participant__@example.invalid' and p.id_vivier is not null";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private Flyway flyway;

	@Test
	void shouldSeedVivierAndLinkParticipantByPhone() throws Exception {
		assertThat(count("select count(*) from vivier")).isEqualTo(1000);
		assertThat(count(DEMO_LINKED)).isEqualTo(25);
		mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content("{\"identifier\":\"participant01@example.invalid\",\"password\":\"participant123\"}"))
				.andExpect(status().isOk());

		assertThat(count(PARTNERS)).isEqualTo(7);
		mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
						.content("{\"identifier\":\"contact@aiobi.example.invalid\",\"password\":\"partenaire123\"}"))
				.andExpect(status().isOk());

		register("participants", "+22665072479", "linked@vivier.invalid", "VIV-1").andExpect(status().isCreated());
		register("participants", "65072479", "bis@vivier.invalid", "VIV-2").andExpect(status().isConflict());
		register("recruiters", "0022665072479", "rh@vivier.invalid", "VIV-3").andExpect(status().isConflict());
		register("participants", "+22600000001", "unknown@vivier.invalid", "VIV-4")
				.andExpect(status().isUnprocessableContent());
		assertThat(count("select count(*) from users where courriel like '%@vivier.invalid'")).isEqualTo(1);

		String linked = "select count(*) from participants p join vivier v on v.id = p.id_vivier "
				+ "join users u on u.id = p.id where u.courriel = 'linked@vivier.invalid' and v.telephone = '65072479'";
		assertThat(count(linked)).isEqualTo(1);

		jdbc.update("update participants set id_vivier = null");
		Thread.sleep(1100); // l'horodatage Flyway, qui force le rejeu, a une précision d'une seconde
		assertThat(flyway.migrate().migrationsExecuted).isEqualTo(3);

		assertThat(count("select count(*) from vivier")).isEqualTo(1000);
		assertThat(count(linked)).isEqualTo(1);
		assertThat(count(DEMO_LINKED)).isEqualTo(25);
		assertThat(count(PARTNERS)).isEqualTo(7);
	}

	private ResultActions register(String resource, String phone, String email, String matricule) throws Exception {
		return mvc.perform(post("/api/" + resource)
				.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
				.contentType(MediaType.APPLICATION_JSON).content("""
				{"phone":"%s","email":"%s","password":"motdepasse1",
				 "matriculeOdc":"%s","firstName":"Awa","lastName":"Sana","companyName":"Demo"}"""
				.formatted(phone, email, matricule)));
	}

	private int count(String sql) {
		return jdbc.queryForObject(sql, Integer.class);
	}
}
