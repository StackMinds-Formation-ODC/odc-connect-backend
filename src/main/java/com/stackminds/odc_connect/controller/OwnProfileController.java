package com.stackminds.odc_connect.controller;

import com.stackminds.odc_connect.dto.AccountClosureRequestDTO;
import com.stackminds.odc_connect.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import com.stackminds.odc_connect.dto.OwnProfileRequestDTO;
import com.stackminds.odc_connect.dto.ParticipantResponseDTO;
import com.stackminds.odc_connect.security.CurrentUser;
import com.stackminds.odc_connect.service.FileKind;
import com.stackminds.odc_connect.service.FileStorageService.StoredFile;
import com.stackminds.odc_connect.service.OwnProfileService;
import jakarta.validation.Valid;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Profil, photo et CV du participant connecté. */
@RestController
@RequestMapping("/api/participants/me")
@RequiredArgsConstructor
public class OwnProfileController {

	private final OwnProfileService service;
	private final CurrentUser currentUser;
	private final AuthService authService;

	@PutMapping
	public ParticipantResponseDTO update(@Valid @RequestBody OwnProfileRequestDTO request) {
		return service.update(currentUser.id(), request);
	}

	@PutMapping("/photo")
	public ParticipantResponseDTO uploadPhoto(@RequestParam("file") MultipartFile file) throws IOException {
		return service.replaceFile(currentUser.id(), FileKind.PHOTO, file.getBytes());
	}

	@PutMapping("/cv")
	public ParticipantResponseDTO uploadCv(@RequestParam("file") MultipartFile file) throws IOException {
		return service.replaceFile(currentUser.id(), FileKind.CV, file.getBytes());
	}

	@GetMapping("/photo")
	public ResponseEntity<byte[]> photo() {
		return download(FileKind.PHOTO, "photo");
	}

	@GetMapping("/cv")
	public ResponseEntity<byte[]> cv() {
		return download(FileKind.CV, "cv");
	}

	@DeleteMapping("/photo")
	public ParticipantResponseDTO removePhoto() {
		return service.removeFile(currentUser.id(), FileKind.PHOTO);
	}

	@DeleteMapping("/cv")
	public ParticipantResponseDTO removeCv() {
		return service.removeFile(currentUser.id(), FileKind.CV);
	}

	private ResponseEntity<byte[]> download(FileKind kind, String baseName) {
		StoredFile file = service.readFile(currentUser.id(), kind);
		ContentDisposition disposition = ContentDisposition.attachment()
				.filename(baseName + "." + file.extension()).build();
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType(file.contentType()))
				.header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
				.body(file.content());
	}

	@PostMapping("/closure")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void closeAccount(@Valid @RequestBody AccountClosureRequestDTO request) {
		authService.closeAccount(currentUser.id(), request);
	}
}
