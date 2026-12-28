package com.stackminds.odc_connect.controller;

import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.RecruiterRequestDTO;
import com.stackminds.odc_connect.dto.RecruiterResponseDTO;
import com.stackminds.odc_connect.security.CurrentUser;
import com.stackminds.odc_connect.service.RecruiterService;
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


@RestController
@RequestMapping("/api/recruiters")
@RequiredArgsConstructor
public class RecruiterController {

    private final RecruiterService recruiterService;
    private final CurrentUser currentUser;

    @PostMapping
    public ResponseEntity<RecruiterResponseDTO> createRecruiter(@Valid @RequestBody RecruiterRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recruiterService.createRecruiter(currentUser.id(), requestDTO));
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<RecruiterResponseDTO>> getAllRecruiters(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(recruiterService.getAllRecruiters(pageable));
    }

    /** L'entreprise connectée lit son propre compte. */
    @GetMapping("/me")
    public ResponseEntity<RecruiterResponseDTO> getOwnAccount() {
        return ResponseEntity.ok(recruiterService.getRecruiterById(currentUser.id()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RecruiterResponseDTO> getRecruiterById(@PathVariable Long id) {
        return ResponseEntity.ok(recruiterService.getRecruiterById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RecruiterResponseDTO> updateRecruiter(
            @PathVariable Long id,
            @Valid @RequestBody RecruiterRequestDTO requestDTO) {
        return ResponseEntity.ok(recruiterService.updateRecruiter(id, requestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecruiter(@PathVariable Long id) {
        recruiterService.deleteRecruiter(id);
        return ResponseEntity.noContent().build();
    }
}
