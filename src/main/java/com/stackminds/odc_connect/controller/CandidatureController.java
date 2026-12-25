package com.stackminds.odc_connect.controller;

import com.stackminds.odc_connect.dto.CandidatureRequestDTO;
import com.stackminds.odc_connect.dto.CandidatureResponseDTO;
import com.stackminds.odc_connect.dto.CandidatureStatusRequestDTO;
import com.stackminds.odc_connect.service.CandidatureService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/candidatures")
@RequiredArgsConstructor
public class CandidatureController {

    private final CandidatureService candidatureService;

    @PostMapping
    public ResponseEntity<CandidatureResponseDTO> apply(@Valid @RequestBody CandidatureRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(candidatureService.apply(requestDTO));
    }

    @GetMapping("/participant/{participantId}")
    public ResponseEntity<List<CandidatureResponseDTO>> getByParticipant(@PathVariable Long participantId) {
        return ResponseEntity.ok(candidatureService.getByParticipant(participantId));
    }

    @GetMapping("/offer/{offerId}")
    public ResponseEntity<List<CandidatureResponseDTO>> getByOffer(@PathVariable Long offerId) {
        return ResponseEntity.ok(candidatureService.getByOffer(offerId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CandidatureResponseDTO> getCandidatureById(@PathVariable Long id) {
        return ResponseEntity.ok(candidatureService.getCandidatureById(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<CandidatureResponseDTO> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody CandidatureStatusRequestDTO requestDTO) {
        return ResponseEntity.ok(candidatureService.changeStatus(id, requestDTO));
    }
}
