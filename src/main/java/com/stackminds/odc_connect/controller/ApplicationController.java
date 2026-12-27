package com.stackminds.odc_connect.controller;

import com.stackminds.odc_connect.dto.ApplicationRequestDTO;
import com.stackminds.odc_connect.dto.ApplicationResponseDTO;
import com.stackminds.odc_connect.dto.ApplicationStatusRequestDTO;
import com.stackminds.odc_connect.service.ApplicationService;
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
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping
    public ResponseEntity<ApplicationResponseDTO> apply(@Valid @RequestBody ApplicationRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(applicationService.apply(requestDTO));
    }

    @GetMapping("/participant/{participantId}")
    public ResponseEntity<List<ApplicationResponseDTO>> getByParticipant(@PathVariable Long participantId) {
        return ResponseEntity.ok(applicationService.getByParticipant(participantId));
    }

    @GetMapping("/offer/{offerId}")
    public ResponseEntity<List<ApplicationResponseDTO>> getByOffer(@PathVariable Long offerId) {
        return ResponseEntity.ok(applicationService.getByOffer(offerId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationResponseDTO> getApplicationById(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getApplicationById(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApplicationResponseDTO> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusRequestDTO requestDTO) {
        return ResponseEntity.ok(applicationService.changeStatus(id, requestDTO));
    }
}
