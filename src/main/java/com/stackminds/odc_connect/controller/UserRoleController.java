package com.stackminds.odc_connect.controller;

import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.UserRoleRequestDTO;
import com.stackminds.odc_connect.dto.UserRoleResponseDTO;
import com.stackminds.odc_connect.service.UserRoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/user-roles")
@RequiredArgsConstructor
public class UserRoleController {

    private final UserRoleService userRoleService;

    @PostMapping
    public ResponseEntity<UserRoleResponseDTO> assignRole(@Valid @RequestBody UserRoleRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userRoleService.assignRole(requestDTO));
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<UserRoleResponseDTO>> getRolesByUser(
            @RequestParam("userId") Long userId, @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(userRoleService.getRolesByUser(userId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserRoleResponseDTO> getUserRoleById(@PathVariable Long id) {
        return ResponseEntity.ok(userRoleService.getUserRoleById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeRole(@PathVariable Long id) {
        userRoleService.removeRole(id);
        return ResponseEntity.noContent().build();
    }
}
