package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.VivierImportResponseDTO;
import com.stackminds.odc_connect.dto.VivierImportResponseDTO.Rejected;
import com.stackminds.odc_connect.model.PhoneNumbers;
import com.stackminds.odc_connect.model.VivierModel;
import com.stackminds.odc_connect.repository.VivierRepository;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ajout de numéros au vivier depuis Excel. Format : classeur {@code .xlsx}, première feuille, « Téléphone » en A1,
 * puis un numéro par ligne dans la colonne A.
 */
@Service
@RequiredArgsConstructor
public class VivierImportService {

	private static final String HEADER = "Téléphone";
	private static final int MAX_NUMBERS = 10_000;
	private static final int MAX_DETAILS = 50;
	private static final Pattern LOCAL_NUMBER = Pattern.compile("[0-9]{8}");
	private static final Pattern SEPARATORS = Pattern.compile("[\\s\\u00a0\\u202f.\\-]");

	private final VivierRepository repository;

	/** Les numéros absents du vivier y sont ajoutés à la suite, dans l'ordre du fichier. */
	@Transactional
	public VivierImportResponseDTO add(byte[] file) {
		Set<String> numbers = new LinkedHashSet<>();
		List<Rejected> rejected = new ArrayList<>();
		int repeated = 0;
		int rejectedCount = 0;
		try (Workbook workbook = open(file)) {
			Sheet sheet = workbook.getSheetAt(0);
			checkHeader(sheet);
			for (Row row : sheet) {
				Cell cell = row.getCell(0);
				if (row.getRowNum() == 0 || cell == null || cell.getCellType() == CellType.BLANK) {
					continue;
				}
				String value = read(cell);
				String phone = PhoneNumbers.normalize(SEPARATORS.matcher(value).replaceAll(""));
				if (phone.isEmpty()) {
					continue;
				}
				if (!LOCAL_NUMBER.matcher(phone).matches()) {
					if (++rejectedCount <= MAX_DETAILS) {
						rejected.add(new Rejected(row.getRowNum() + 1, value.length() > 30 ? value.substring(0, 30) : value));
					}
				} else if (!numbers.add(phone)) {
					repeated++;
				}
				if (numbers.size() > MAX_NUMBERS) {
					throw new IllegalArgumentException(
							"Le fichier contient plus de " + MAX_NUMBERS + " numéros : découpez-le.");
				}
			}
		} catch (IOException e) {
			throw new UncheckedIOException("Lecture du fichier impossible", e);
		}

		Set<String> known = numbers.isEmpty() ? Set.of() : repository.findExistingPhones(numbers);
		List<VivierModel> added = numbers.stream().filter(phone -> !known.contains(phone)).map(phone -> {
			VivierModel entry = new VivierModel();
			entry.setPhone(phone);
			return entry;
		}).toList();
		repository.saveAll(added);
		return new VivierImportResponseDTO(added.size(), known.size() + repeated, rejectedCount, rejected,
				repository.count());
	}

	/** Classeur vierge au format attendu ; la colonne est en texte pour garder les zéros du début. */
	public byte[] template() {
		try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
			Sheet sheet = workbook.createSheet("Vivier");
			CellStyle text = workbook.createCellStyle();
			text.setDataFormat(workbook.createDataFormat().getFormat("@"));
			sheet.setDefaultColumnStyle(0, text);
			sheet.setColumnWidth(0, 24 * 256);

			Font bold = workbook.createFont();
			bold.setBold(true);
			CellStyle header = workbook.createCellStyle();
			header.cloneStyleFrom(text);
			header.setFont(bold);
			Cell title = sheet.createRow(0).createCell(0);
			title.setCellValue(HEADER);
			title.setCellStyle(header);

			Sheet help = workbook.createSheet("Consignes");
			List<String> lines = List.of(
					"Saisissez un numéro par ligne dans la colonne A de la feuille « Vivier », sous « Téléphone ».",
					"Numéro à 8 chiffres ; l'indicatif 226, les espaces, points et tirets sont acceptés.",
					"Les numéros déjà présents dans le vivier sont ignorés.");
			for (int i = 0; i < lines.size(); i++) {
				help.createRow(i).createCell(0).setCellValue(lines.get(i));
			}
			workbook.write(out);
			return out.toByteArray();
		} catch (IOException e) {
			throw new UncheckedIOException("Création du modèle impossible", e);
		}
	}

	private static Workbook open(byte[] file) {
		try {
			return new XSSFWorkbook(new ByteArrayInputStream(file));
		} catch (IOException | RuntimeException e) {
			// POI refuse par des exceptions variées un fichier vide, abîmé ou d'un autre format (.xls, CSV).
			throw new IllegalArgumentException("Ce fichier n'est pas un classeur Excel (.xlsx) lisible.");
		}
	}

	private static void checkHeader(Sheet sheet) {
		Row first = sheet.getRow(0);
		Cell cell = first == null ? null : first.getCell(0);
		if (cell == null || !HEADER.equalsIgnoreCase(new DataFormatter().formatCellValue(cell).strip())) {
			throw new IllegalArgumentException(
					"Format non reconnu : la cellule A1 de la première feuille doit contenir « " + HEADER + " ».");
		}
	}

	/** Une cellule numérique a perdu le zéro initial du numéro : 5821530 redevient 05821530. */
	private static String read(Cell cell) {
		CellType type = cell.getCellType() == CellType.FORMULA ? cell.getCachedFormulaResultType() : cell.getCellType();
		if (type == CellType.NUMERIC) {
			String digits = BigDecimal.valueOf(cell.getNumericCellValue()).stripTrailingZeros().toPlainString();
			return digits.matches("[0-9]{7}") ? "0" + digits : digits;
		}
		if (type == CellType.STRING) {
			return cell.getStringCellValue().strip();
		}
		return new DataFormatter().formatCellValue(cell);
	}
}
