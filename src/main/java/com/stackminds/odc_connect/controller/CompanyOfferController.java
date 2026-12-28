package com.stackminds.odc_connect.controller;

import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.dto.OfferStatsResponseDTO;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.CompanyOfferRequestDTO;
import com.stackminds.odc_connect.dto.OfferResponseDTO;
import com.stackminds.odc_connect.security.CurrentUser;
import com.stackminds.odc_connect.service.CompanyOfferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/** Offres de l'entreprise connectée. */
@RestController
@RequestMapping("/api/recruiters/me/offers")
@RequiredArgsConstructor
public class CompanyOfferController {

	private final CompanyOfferService service;
	private final CurrentUser currentUser;

	@GetMapping
	public PageResponseDTO<OfferResponseDTO> list(@PageableDefault(size = 20) Pageable pageable) {
		return service.list(currentUser.id(), pageable);
	}

	@GetMapping("/stats")
	public OfferStatsResponseDTO stats() {
		return service.stats(currentUser.id());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public OfferResponseDTO create(@Valid @RequestBody CompanyOfferRequestDTO request) {
		return service.create(currentUser.id(), request);
	}

	@PutMapping("/{id}")
	public OfferResponseDTO update(@PathVariable Long id, @Valid @RequestBody CompanyOfferRequestDTO request) {
		return service.update(currentUser.id(), id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		service.delete(currentUser.id(), id);
	}

	@PutMapping("/{id}/poster")
	public OfferResponseDTO uploadPoster(@PathVariable Long id, @RequestParam("file") MultipartFile file)
			throws IOException {
		return service.replacePoster(currentUser.id(), id, file.getBytes());
	}

	@GetMapping("/{id}/poster")
	public ResponseEntity<byte[]> poster(@PathVariable Long id) {
		return FileResponses.of(service.readPoster(currentUser.id(), id));
	}

	@DeleteMapping("/{id}/poster")
	public OfferResponseDTO removePoster(@PathVariable Long id) {
		return service.removePoster(currentUser.id(), id);
	}
}
