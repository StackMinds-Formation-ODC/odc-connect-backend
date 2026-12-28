package com.stackminds.odc_connect.controller;

import com.stackminds.odc_connect.dto.OfferResponseDTO;
import com.stackminds.odc_connect.security.CurrentUser;
import com.stackminds.odc_connect.service.PublishedOfferService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Offres publiées, pour les participants. */
@RestController
@RequestMapping("/api/offers/published")
@RequiredArgsConstructor
public class PublishedOfferController {

	private final PublishedOfferService service;
	private final CurrentUser currentUser;

	@GetMapping
	public List<OfferResponseDTO> list() {
		return service.list(currentUser.id());
	}

	@GetMapping("/{id}/poster")
	public ResponseEntity<byte[]> poster(@PathVariable Long id) {
		return FileResponses.of(service.readPoster(currentUser.id(), id));
	}
}
