package com.stackminds.odc_connect.controller;

import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.ApplicationStatusRequestDTO;
import com.stackminds.odc_connect.dto.CandidateProfileDTO;
import com.stackminds.odc_connect.dto.CandidateSummaryDTO;
import com.stackminds.odc_connect.dto.InterviewRequestDTO;
import com.stackminds.odc_connect.model.ApplicationStatusEnum;
import com.stackminds.odc_connect.security.CurrentUser;
import com.stackminds.odc_connect.service.CandidateService;
import com.stackminds.odc_connect.service.FileKind;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Candidatures reçues par l'entreprise connectée. */
@RestController
@RequestMapping("/api/recruiters/me/applications")
@RequiredArgsConstructor
public class CandidateController {

	private final CandidateService service;
	private final CurrentUser currentUser;

	@GetMapping
	public PageResponseDTO<CandidateSummaryDTO> list(@RequestParam(required = false) ApplicationStatusEnum status,
			@PageableDefault(size = 20) Pageable pageable) {
		return service.list(currentUser.id(), status, pageable);
	}

	@GetMapping("/{id}")
	public CandidateProfileDTO open(@PathVariable Long id) {
		return service.open(currentUser.id(), id);
	}

	@PatchMapping("/{id}/status")
	public CandidateSummaryDTO changeStatus(@PathVariable Long id,
			@Valid @RequestBody ApplicationStatusRequestDTO request) {
		return service.changeStatus(currentUser.id(), id, request);
	}

	@PutMapping("/{id}/interview")
	public CandidateSummaryDTO scheduleInterview(@PathVariable Long id,
			@Valid @RequestBody InterviewRequestDTO request) {
		return service.scheduleInterview(currentUser.id(), id, request);
	}

	@DeleteMapping("/{id}/interview")
	public CandidateSummaryDTO cancelInterview(@PathVariable Long id) {
		return service.cancelInterview(currentUser.id(), id);
	}

	@GetMapping("/{id}/photo")
	public ResponseEntity<byte[]> photo(@PathVariable Long id) {
		return FileResponses.of(service.readFile(currentUser.id(), id, FileKind.PHOTO));
	}

	@GetMapping("/{id}/cv")
	public ResponseEntity<byte[]> cv(@PathVariable Long id) {
		return FileResponses.of(service.readFile(currentUser.id(), id, FileKind.CV));
	}
}
