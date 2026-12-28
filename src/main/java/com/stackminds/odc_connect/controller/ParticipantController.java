package com.stackminds.odc_connect.controller;

import com.stackminds.odc_connect.security.CurrentUser;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.ParticipantRequestDTO;
import com.stackminds.odc_connect.dto.ParticipantResponseDTO;
import com.stackminds.odc_connect.dto.ParticipantStatsResponseDTO;
import com.stackminds.odc_connect.service.ParticipantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/participants")
@RequiredArgsConstructor
public class ParticipantController {

    private final ParticipantService participantService;
    private final CurrentUser currentUser;

    @PostMapping
    public ResponseEntity<ParticipantResponseDTO> createParticipant(@Valid @RequestBody ParticipantRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(participantService.createParticipant(requestDTO));
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<ParticipantResponseDTO>> getParticipants(
            @RequestParam(defaultValue = "") String search,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(participantService.getParticipants(search, pageable));
    }

    @GetMapping("/stats")
    public ResponseEntity<ParticipantStatsResponseDTO> getStats() {
        return ResponseEntity.ok(participantService.getStats());
    }

    @GetMapping("/me")
    public ResponseEntity<ParticipantResponseDTO> getOwnProfile() {
        return ResponseEntity.ok(participantService.getOwnProfile(currentUser.id()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ParticipantResponseDTO> getParticipantById(@PathVariable Long id) {
        return ResponseEntity.ok(participantService.getParticipantById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ParticipantResponseDTO> updateParticipant(
            @PathVariable Long id,
            @Valid @RequestBody ParticipantRequestDTO requestDTO) {
        return ResponseEntity.ok(participantService.updateParticipant(id, requestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteParticipant(@PathVariable Long id) {
        participantService.deleteParticipant(id);
        return ResponseEntity.noContent().build();
    }
}
