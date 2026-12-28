package com.stackminds.odc_connect.controller;

import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.RolePermissionRequestDTO;
import com.stackminds.odc_connect.dto.RolePermissionResponseDTO;
import com.stackminds.odc_connect.service.RolePermissionService;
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
@RequestMapping("/api/role-permissions")
@RequiredArgsConstructor
public class RolePermissionController {

    private final RolePermissionService rolePermissionService;

    @PostMapping
    public ResponseEntity<RolePermissionResponseDTO> grantPermission(@Valid @RequestBody RolePermissionRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rolePermissionService.grantPermission(requestDTO));
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<RolePermissionResponseDTO>> getPermissionsByRole(
            @RequestParam(name = "roleId") Long roleId, @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(rolePermissionService.getPermissionsByRole(roleId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RolePermissionResponseDTO> getRolePermissionById(@PathVariable Long id) {
        return ResponseEntity.ok(rolePermissionService.getRolePermissionById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> revokePermission(@PathVariable Long id) {
        rolePermissionService.revokePermission(id);
        return ResponseEntity.noContent().build();
    }
}
