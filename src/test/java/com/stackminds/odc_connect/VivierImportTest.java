package com.stackminds.odc_connect;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Import Excel dans le vivier ; chaque test est annulé pour ne pas changer le vivier des autres. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
@Tag("integration")
class VivierImportTest {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void shouldAppendNewNumbersInFileOrder() throws Exception {
		int before = count();
		// 65072479 vient du seed ; la cellule numérique a perdu son zéro initial.
		byte[] file = filledTemplate("+226 70 99 00 02", 5999999d, "65072479", "1234", "", "70-99-00-01",
				"0022670990002", "abc");

		upload(file, admin()).andExpect(status().isOk())
				.andExpect(jsonPath("$.added").value(3))
				.andExpect(jsonPath("$.alreadyPresent").value(2))
				.andExpect(jsonPath("$.rejectedCount").value(2))
				.andExpect(jsonPath("$.rejected[0].row").value(5))
				.andExpect(jsonPath("$.rejected[0].value").value("1234"))
				.andExpect(jsonPath("$.rejected[1].row").value(9))
				.andExpect(jsonPath("$.total").value(before + 3));

		assertThat(jdbc.queryForList("select phone from vivier order by id desc limit 3", String.class))
				.containsExactly("70990001", "05999999", "70990002");

		upload(file, admin()).andExpect(jsonPath("$.added").value(0)).andExpect(jsonPath("$.total").value(before + 3));
	}

	@Test
	void shouldRefuseAnotherFormatAndOtherRoles() throws Exception {
		int before = count();
		upload("Téléphone\n70990003\n".getBytes(), admin()).andExpect(status().isBadRequest());
		try (var workbook = new XSSFWorkbook(); var out = new ByteArrayOutputStream()) {
			workbook.createSheet().createRow(0).createCell(0).setCellValue("70990003");
			workbook.write(out);
			upload(out.toByteArray(), admin()).andExpect(status().isBadRequest());
		}
		var participant = jwt().authorities(new SimpleGrantedAuthority("ROLE_PARTICIPANT"));
		upload(filledTemplate("70990003"), participant).andExpect(status().isForbidden());
		mvc.perform(get("/api/vivier/template").with(participant)).andExpect(status().isForbidden());
		assertThat(count()).isEqualTo(before);
	}

	private JwtRequestPostProcessor admin() {
		return jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
	}

	private int count() {
		return jdbc.queryForObject("select count(*) from vivier", Integer.class);
	}

	private ResultActions upload(byte[] content, JwtRequestPostProcessor user) throws Exception {
		return mvc.perform(multipart("/api/vivier/import")
				.file(new MockMultipartFile("file", "vivier.xlsx", null, content)).with(user));
	}

	/** Le modèle téléchargé, rempli d'un numéro par ligne. */
	private byte[] filledTemplate(Object... values) throws Exception {
		byte[] template = mvc.perform(get("/api/vivier/template").with(admin()))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsByteArray();
		return fill(template, values);
	}

	private static byte[] fill(byte[] template, Object[] values) throws IOException {
		try (var workbook = new XSSFWorkbook(new ByteArrayInputStream(template));
				var out = new ByteArrayOutputStream()) {
			Sheet sheet = workbook.getSheetAt(0);
			for (int i = 0; i < values.length; i++) {
				Row row = sheet.createRow(i + 1);
				if (values[i] instanceof Double number) {
					row.createCell(0).setCellValue(number);
				} else {
					row.createCell(0).setCellValue((String) values[i]);
				}
			}
			workbook.write(out);
			return out.toByteArray();
		}
	}
}
