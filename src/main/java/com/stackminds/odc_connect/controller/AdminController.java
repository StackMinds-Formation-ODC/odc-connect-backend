package com.stackminds.odc_connect.controller;

import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.security.CurrentUser;
import com.stackminds.odc_connect.dto.AccountDecisionRequestDTO;
import com.stackminds.odc_connect.dto.AdminAccountRequestDTO;
import com.stackminds.odc_connect.dto.AdminRequestDTO;
import com.stackminds.odc_connect.dto.AdminResponseDTO;
import com.stackminds.odc_connect.dto.UserResponseDTO;
import com.stackminds.odc_connect.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admins")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final CurrentUser currentUser;

    @PostMapping
    public ResponseEntity<AdminResponseDTO> createAdmin(@Valid @RequestBody AdminRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adminService.createAdmin(requestDTO));
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<AdminResponseDTO>> getAllAdmins(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(adminService.getAllAdmins(pageable));
    }

    @GetMapping("/me")
    public ResponseEntity<AdminResponseDTO> getOwnAccount() {
        return ResponseEntity.ok(adminService.getAdminById(currentUser.id()));
    }

    @PutMapping("/me")
    public ResponseEntity<AdminResponseDTO> updateOwnAccount(@Valid @RequestBody AdminAccountRequestDTO requestDTO) {
        return ResponseEntity.ok(adminService.updateOwnAccount(currentUser.id(), requestDTO));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdminResponseDTO> getAdminById(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getAdminById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AdminResponseDTO> updateAdmin(
            @PathVariable Long id,
            @Valid @RequestBody AdminRequestDTO requestDTO) {
        return ResponseEntity.ok(adminService.updateAdmin(id, requestDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAdmin(@PathVariable Long id) {
        adminService.deleteAdmin(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/users/{userId}/status")
    public ResponseEntity<UserResponseDTO> decideAccount(
            @PathVariable Long userId,
            @Valid @RequestBody AccountDecisionRequestDTO requestDTO) {
        return ResponseEntity.ok(adminService.decideAccount(currentUser.id(), userId, requestDTO));
    }
}
