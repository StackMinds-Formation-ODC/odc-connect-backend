package com.stackminds.odc_connect.controller;

import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.dto.ApplicationStatsResponseDTO;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.ApplicationResponseDTO;
import com.stackminds.odc_connect.dto.OwnApplicationDetailDTO;
import com.stackminds.odc_connect.dto.OwnApplicationRequestDTO;
import com.stackminds.odc_connect.security.CurrentUser;
import com.stackminds.odc_connect.service.OwnApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Candidatures du participant connecté. */
@RestController
@RequestMapping("/api/participants/me/applications")
@RequiredArgsConstructor
public class OwnApplicationController {

	private final OwnApplicationService service;
	private final CurrentUser currentUser;

	@GetMapping
	public PageResponseDTO<ApplicationResponseDTO> list(@PageableDefault(size = 20) Pageable pageable) {
		return service.list(currentUser.id(), pageable);
	}

	@GetMapping("/stats")
	public ApplicationStatsResponseDTO stats() {
		return service.stats(currentUser.id());
	}

	@GetMapping("/{id}")
	public OwnApplicationDetailDTO detail(@PathVariable Long id) {
		return service.detail(currentUser.id(), id);
	}

	@GetMapping("/{id}/poster")
	public ResponseEntity<byte[]> poster(@PathVariable Long id) {
		return FileResponses.of(service.readPoster(currentUser.id(), id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ApplicationResponseDTO apply(@Valid @RequestBody OwnApplicationRequestDTO request) {
		return service.apply(currentUser.id(), request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void cancel(@PathVariable Long id) {
		service.cancel(currentUser.id(), id);
	}
}
