package com.stackminds.odc_connect.controller;

import com.stackminds.odc_connect.dto.ParticipantProfileRequestDTO;
import com.stackminds.odc_connect.dto.ParticipantRequestDTO;
import com.stackminds.odc_connect.dto.ParticipantResponseDTO;
import com.stackminds.odc_connect.dto.ParticipantSkillRequestDTO;
import com.stackminds.odc_connect.service.ParticipantService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/participants")
@RequiredArgsConstructor
public class ParticipantController {

	private final ParticipantService participantService;

	@PostMapping
	public ResponseEntity<ParticipantResponseDTO> createParticipant(@Valid @RequestBody ParticipantRequestDTO requestDTO) {
		return ResponseEntity.status(HttpStatus.CREATED).body(participantService.createParticipant(requestDTO));
	}

	@GetMapping
	public ResponseEntity<List<ParticipantResponseDTO>> getAllParticipants() {
		return ResponseEntity.ok(participantService.getAllParticipants());
	}

	@GetMapping("/{id}")
	public ResponseEntity<ParticipantResponseDTO> getParticipantById(@PathVariable Long id) {
		return ResponseEntity.ok(participantService.getParticipantById(id));
	}

	@PutMapping("/{id}")
	public ResponseEntity<ParticipantResponseDTO> updateProfile(
			@PathVariable Long id,
			@Valid @RequestBody ParticipantProfileRequestDTO requestDTO) {
		return ResponseEntity.ok(participantService.updateProfile(id, requestDTO));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteParticipant(@PathVariable Long id) {
		participantService.deleteParticipant(id);
		return ResponseEntity.noContent().build();
	}

	/** Ajoute la compétence au profil, ou met à jour son niveau si elle y est déjà. */
	@PutMapping("/{id}/skills/{skillId}")
	public ResponseEntity<ParticipantResponseDTO> saveSkill(
			@PathVariable Long id,
			@PathVariable Long skillId,
			@Valid @RequestBody ParticipantSkillRequestDTO requestDTO) {
		return ResponseEntity.ok(participantService.saveSkill(id, skillId, requestDTO));
	}

	@DeleteMapping("/{id}/skills/{skillId}")
	public ResponseEntity<ParticipantResponseDTO> removeSkill(@PathVariable Long id, @PathVariable Long skillId) {
		return ResponseEntity.ok(participantService.removeSkill(id, skillId));
	}
}
