package com.stackminds.odc_connect.controller;

import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.OfferSkillRequestDTO;
import com.stackminds.odc_connect.dto.OfferSkillResponseDTO;
import com.stackminds.odc_connect.service.OfferSkillService;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/offer-skills")
@RequiredArgsConstructor
public class OfferSkillController {

    private final OfferSkillService offerSkillService;

    @PostMapping
    public ResponseEntity<OfferSkillResponseDTO> addSkill(@Valid @RequestBody OfferSkillRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(offerSkillService.addSkill(requestDTO));
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<OfferSkillResponseDTO>> getSkillsByOffer(
            @RequestParam(name = "offerId") Long offerId, @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(offerSkillService.getSkillsByOffer(offerId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OfferSkillResponseDTO> getOfferSkillById(@PathVariable Long id) {
        return ResponseEntity.ok(offerSkillService.getOfferSkillById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OfferSkillResponseDTO> updateOfferSkill(
            @PathVariable Long id,
            @Valid @RequestBody OfferSkillRequestDTO requestDTO) {
        return ResponseEntity.ok(offerSkillService.updateOfferSkill(id, requestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeSkill(@PathVariable Long id) {
        offerSkillService.removeSkill(id);
        return ResponseEntity.noContent().build();
    }
}
