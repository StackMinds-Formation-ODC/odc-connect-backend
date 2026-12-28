package com.stackminds.odc_connect.controller;

import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.security.CurrentUser;
import com.stackminds.odc_connect.dto.OfferModerationRequestDTO;
import com.stackminds.odc_connect.dto.OfferRequestDTO;
import com.stackminds.odc_connect.dto.OfferResponseDTO;
import com.stackminds.odc_connect.model.OfferStatusEnum;
import com.stackminds.odc_connect.service.FileStorageService.StoredFile;
import com.stackminds.odc_connect.service.OfferService;
import jakarta.validation.Valid;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/offers")
@RequiredArgsConstructor
public class OfferController {

    private final OfferService offerService;
    private final CurrentUser currentUser;

    @PostMapping
    public ResponseEntity<OfferResponseDTO> createOffer(
            @RequestParam(name = "recruiterId") Long recruiterId,
            @Valid @RequestBody OfferRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(offerService.createOffer(recruiterId, requestDTO));
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<OfferResponseDTO>> getOffers(
            @RequestParam(name = "status", required = false) OfferStatusEnum status,
            @RequestParam(name = "recruiterId", required = false) Long recruiterId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(offerService.getOffers(status, recruiterId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OfferResponseDTO> getOfferById(@PathVariable Long id) {
        return ResponseEntity.ok(offerService.getOfferById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OfferResponseDTO> updateOffer(
            @PathVariable Long id,
            @Valid @RequestBody OfferRequestDTO requestDTO) {
        return ResponseEntity.ok(offerService.updateOffer(id, requestDTO));
    }

    @PatchMapping("/{id}/moderation")
    public ResponseEntity<OfferResponseDTO> moderateOffer(
            @PathVariable Long id,
            @Valid @RequestBody OfferModerationRequestDTO requestDTO) {
        return ResponseEntity.ok(offerService.moderateOffer(id, currentUser.id(), requestDTO));
    }

    @PostMapping("/{id}/unpublish")
    public ResponseEntity<OfferResponseDTO> unpublishOffer(@PathVariable Long id) {
        return ResponseEntity.ok(offerService.unpublishOffer(id));
    }

    @PutMapping("/{id}/poster")
    public ResponseEntity<OfferResponseDTO> uploadPoster(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(offerService.replacePoster(id, file.getBytes()));
    }

    @GetMapping("/{id}/poster")
    public ResponseEntity<byte[]> getPoster(@PathVariable Long id) {
        StoredFile file = offerService.readPoster(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .body(file.content());
    }

    @DeleteMapping("/{id}/poster")
    public ResponseEntity<OfferResponseDTO> removePoster(@PathVariable Long id) {
        return ResponseEntity.ok(offerService.removePoster(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOffer(@PathVariable Long id) {
        offerService.deleteOffer(id);
        return ResponseEntity.noContent().build();
    }
}
