package com.stackminds.odc_connect.mapper;

import com.stackminds.odc_connect.dto.RoleRequestDTO;
import com.stackminds.odc_connect.dto.RoleResponseDTO;
import com.stackminds.odc_connect.model.RoleModel;
import org.springframework.stereotype.Component;

@Component
public class RoleMapper {

    public RoleModel toEntity(RoleRequestDTO dto) {
        RoleModel role = new RoleModel();
        updateEntity(dto, role);
        return role;
    }

    public void updateEntity(RoleRequestDTO dto, RoleModel role) {
        role.setName(dto.getName());
        role.setDescription(dto.getDescription());
    }

    public RoleResponseDTO toResponseDTO(RoleModel role) {
        return RoleResponseDTO.builder()
                .id(role.getId())
                .name(role.getName())
                .description(role.getDescription())
                .build();
    }
}
