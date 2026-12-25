package com.stackminds.odc_connect.mapper;

import com.stackminds.odc_connect.dto.ParticipantRequestDTO;
import com.stackminds.odc_connect.dto.ParticipantResponseDTO;
import com.stackminds.odc_connect.model.ParticipantModel;
import org.springframework.stereotype.Component;

@Component
public class ParticipantMapper {

    public ParticipantModel toEntity(ParticipantRequestDTO dto) {
        ParticipantModel participant = new ParticipantModel();
        updateEntity(dto, participant);
        return participant;
    }

    public void updateEntity(ParticipantRequestDTO dto, ParticipantModel participant) {
        participant.setPhone(dto.getPhone());
        participant.setEmail(dto.getEmail());
        participant.setMatricule_odc(dto.getMatriculeOdc());
        participant.setFirst_name(dto.getFirstName());
        participant.setLast_name(dto.getLastName());
        participant.setBio(dto.getBio());
        participant.setCv_pdf_url(dto.getCvPdfUrl());
    }

    public ParticipantResponseDTO toResponseDTO(ParticipantModel p) {
        return ParticipantResponseDTO.builder()
                .id(p.getId())
                .phone(p.getPhone())
                .email(p.getEmail())
                .status(p.getStatus())
                .createdAt(p.getCreated_at())
                .matriculeOdc(p.getMatricule_odc())
                .firstName(p.getFirst_name())
                .lastName(p.getLast_name())
                .bio(p.getBio())
                .cvPdfUrl(p.getCv_pdf_url())
                .completionScore(p.getCompletion_score())
                .build();
    }
}
