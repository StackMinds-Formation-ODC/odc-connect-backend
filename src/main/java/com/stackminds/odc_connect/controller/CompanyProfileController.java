package com.stackminds.odc_connect.controller;

import com.stackminds.odc_connect.dto.AccountClosureRequestDTO;
import com.stackminds.odc_connect.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import com.stackminds.odc_connect.dto.CompanyProfileRequestDTO;
import com.stackminds.odc_connect.dto.RecruiterResponseDTO;
import com.stackminds.odc_connect.security.CurrentUser;
import com.stackminds.odc_connect.service.CompanyProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/** Profil et logo de l'entreprise connectée. */
@RestController
@RequestMapping("/api/recruiters/me")
@RequiredArgsConstructor
public class CompanyProfileController {

	private final CompanyProfileService service;
	private final CurrentUser currentUser;
	private final AuthService authService;

	@PutMapping
	public RecruiterResponseDTO update(@Valid @RequestBody CompanyProfileRequestDTO request) {
		return service.update(currentUser.id(), request);
	}

	@PutMapping("/logo")
	public RecruiterResponseDTO uploadLogo(@RequestParam("file") MultipartFile file) throws IOException {
		return service.replaceLogo(currentUser.id(), file.getBytes());
	}

	@GetMapping("/logo")
	public ResponseEntity<byte[]> logo() {
		return FileResponses.of(service.readLogo(currentUser.id()));
	}

	@DeleteMapping("/logo")
	public RecruiterResponseDTO removeLogo() {
		return service.removeLogo(currentUser.id());
	}

	@PostMapping("/closure")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void closeAccount(@Valid @RequestBody AccountClosureRequestDTO request) {
		authService.closeAccount(currentUser.id(), request);
	}
}
