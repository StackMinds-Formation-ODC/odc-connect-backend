package com.stackminds.odc_connect.mapper;

import com.stackminds.odc_connect.dto.RecruiterRequestDTO;
import com.stackminds.odc_connect.dto.RecruiterResponseDTO;
import com.stackminds.odc_connect.model.RecruiterModel;
import org.springframework.stereotype.Component;

@Component
public class RecruiterMapper {

    /**
     * Convertit un DTO de création en Entité JPA (le mot de passe est haché par le service).
     */
    public RecruiterModel toEntity(RecruiterRequestDTO dto) {
        RecruiterModel recruiter = new RecruiterModel();
        updateEntity(dto, recruiter);
        return recruiter;
    }

    public void updateEntity(RecruiterRequestDTO dto, RecruiterModel recruiter) {
        recruiter.setPhone(dto.getPhone());
        recruiter.setEmail(dto.getEmail());
        recruiter.setCompany_name(dto.getCompanyName());
        recruiter.setCompany_logo(dto.getCompanyLogo());
        recruiter.setSector(dto.getSector());
        recruiter.setWebsite(dto.getWebsite());
    }

    public RecruiterResponseDTO toResponseDTO(RecruiterModel recruiter) {
        return RecruiterResponseDTO.builder()
                .id(recruiter.getId())
                .phone(recruiter.getPhone())
                .email(recruiter.getEmail())
                .status(recruiter.getStatus())
                .createdAt(recruiter.getCreated_at())
                .companyName(recruiter.getCompany_name())
                .companyLogo(recruiter.getCompany_logo())
                .sector(recruiter.getSector())
                .website(recruiter.getWebsite())
                .approved(recruiter.getIs_approved())
                .mustChangePassword(recruiter.getMust_change_password())
                .freelanceAllowed(recruiter.isOdc())
                .build();
    }
}
