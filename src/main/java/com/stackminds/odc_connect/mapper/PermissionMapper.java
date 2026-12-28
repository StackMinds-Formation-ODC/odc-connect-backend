package com.stackminds.odc_connect.mapper;

import com.stackminds.odc_connect.dto.PermissionRequestDTO;
import com.stackminds.odc_connect.dto.PermissionResponseDTO;
import com.stackminds.odc_connect.model.PermissionModel;
import org.springframework.stereotype.Component;

@Component
public class PermissionMapper {

    public PermissionModel toEntity(PermissionRequestDTO dto) {
        PermissionModel permission = new PermissionModel();
        updateEntity(dto, permission);
        return permission;
    }

    public void updateEntity(PermissionRequestDTO dto, PermissionModel permission) {
        permission.setCode(dto.getCode());
        permission.setDescription(dto.getDescription());
        permission.setResource(dto.getResource());
        permission.setAction(dto.getAction());
    }

    public PermissionResponseDTO toResponseDTO(PermissionModel p) {
        return PermissionResponseDTO.builder()
                .id(p.getId())
                .code(p.getCode())
                .description(p.getDescription())
                .resource(p.getResource())
                .action(p.getAction())
                .build();
    }
}
