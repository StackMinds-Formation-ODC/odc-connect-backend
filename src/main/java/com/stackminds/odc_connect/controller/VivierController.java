package com.stackminds.odc_connect.controller;

import com.stackminds.odc_connect.dto.VivierImportResponseDTO;
import com.stackminds.odc_connect.service.VivierImportService;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Réservé à l'administrateur (voir {@code SecurityConfig}). */
@RestController
@RequestMapping("/api/vivier")
@RequiredArgsConstructor
public class VivierController {

	private static final MediaType XLSX =
			MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

	private final VivierImportService importService;

	@PostMapping("/import")
	public VivierImportResponseDTO importNumbers(@RequestParam("file") MultipartFile file) throws IOException {
		return importService.add(file.getBytes());
	}

	@GetMapping("/template")
	public ResponseEntity<byte[]> template() {
		return ResponseEntity.ok()
				.contentType(XLSX)
				.header(HttpHeaders.CONTENT_DISPOSITION,
						ContentDisposition.attachment().filename("modele-vivier.xlsx").build().toString())
				.body(importService.template());
	}
}
