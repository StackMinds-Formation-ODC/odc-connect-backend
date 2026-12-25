package com.stackminds.odc_connect.mapper;

import com.stackminds.odc_connect.dto.RolePermissionResponseDTO;
import com.stackminds.odc_connect.model.PermissionModel;
import com.stackminds.odc_connect.model.RoleModel;
import com.stackminds.odc_connect.model.RolePermissionModel;
import org.springframework.stereotype.Component;

@Component
public class RolePermissionMapper {

    public RolePermissionModel toEntity(RoleModel role, PermissionModel permission) {
        RolePermissionModel rolePermission = new RolePermissionModel();
        rolePermission.setRole(role);
        rolePermission.setPermission(permission);
        return rolePermission;
    }

    public RolePermissionResponseDTO toResponseDTO(RolePermissionModel rp) {
        return RolePermissionResponseDTO.builder()
                .id(rp.getId())
                .roleId(rp.getRole().getId())
                .permissionId(rp.getPermission().getId())
                .permissionCode(rp.getPermission().getCode())
                .grantedAt(rp.getGranted_at())
                .build();
    }
}
