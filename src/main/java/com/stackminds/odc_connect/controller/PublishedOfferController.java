package com.stackminds.odc_connect.controller;

import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.RequestParam;
import com.stackminds.odc_connect.model.OfferTypeEnum;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.OfferResponseDTO;
import com.stackminds.odc_connect.security.CurrentUser;
import com.stackminds.odc_connect.service.PublishedOfferService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/** Offres publiées, pour les participants. */
@RestController
@RequestMapping("/api/offers/published")
@RequiredArgsConstructor
public class PublishedOfferController {

	private final PublishedOfferService service;
	private final CurrentUser currentUser;

	@GetMapping
	public PageResponseDTO<OfferResponseDTO> list(@RequestParam(defaultValue = "") String search,
			@RequestParam(required = false) OfferTypeEnum type, @PageableDefault(size = 20) Pageable pageable) {
		return service.search(currentUser.id(), search, type, pageable);
	}

	@GetMapping("/{id}/poster")
	public ResponseEntity<byte[]> poster(@PathVariable Long id) {
		return FileResponses.of(service.readPoster(currentUser.id(), id));
	}
}
