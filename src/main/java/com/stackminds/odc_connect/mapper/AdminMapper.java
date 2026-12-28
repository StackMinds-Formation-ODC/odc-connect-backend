package com.stackminds.odc_connect.mapper;

import com.stackminds.odc_connect.dto.AdminRequestDTO;
import com.stackminds.odc_connect.dto.AdminResponseDTO;
import com.stackminds.odc_connect.model.AdminModel;
import org.springframework.stereotype.Component;

@Component
public class AdminMapper {

    public AdminModel toEntity(AdminRequestDTO dto) {
        AdminModel admin = new AdminModel();
        updateEntity(dto, admin);
        return admin;
    }

    public void updateEntity(AdminRequestDTO dto, AdminModel admin) {
        admin.setPhone(dto.getPhone());
        admin.setEmail(dto.getEmail());
    }

    public AdminResponseDTO toResponseDTO(AdminModel admin) {
        return AdminResponseDTO.builder()
                .id(admin.getId())
                .firstName(admin.getFirst_name())
                .lastName(admin.getLast_name())
                .phone(admin.getPhone())
                .email(admin.getEmail())
                .status(admin.getStatus())
                .createdAt(admin.getCreated_at())
                .build();
    }
}
