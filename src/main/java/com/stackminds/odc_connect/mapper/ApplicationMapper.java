package com.stackminds.odc_connect.mapper;

import com.stackminds.odc_connect.dto.ApplicationRequestDTO;
import com.stackminds.odc_connect.dto.ApplicationResponseDTO;
import com.stackminds.odc_connect.model.ApplicationModel;
import com.stackminds.odc_connect.model.OfferModel;
import com.stackminds.odc_connect.model.ParticipantModel;
import org.springframework.stereotype.Component;

@Component
public class ApplicationMapper {

    public ApplicationModel toEntity(ApplicationRequestDTO dto, ParticipantModel participant, OfferModel offer) {
        ApplicationModel application = new ApplicationModel();
        application.setParticipant(participant);
        application.setOffer(offer);
        application.setCover_letter(dto.getCoverLetter());
        return application;
    }

    public ApplicationResponseDTO toResponseDTO(ApplicationModel c) {
        return ApplicationResponseDTO.builder()
                .id(c.getId())
                .participantId(c.getParticipant().getId())
                .offerId(c.getOffer().getId())
                .offerTitle(c.getOffer().getTitle())
                .appliedAt(c.getApplied_at())
                .status(c.getStatus())
                .coverLetter(c.getCover_letter())
                .build();
    }
}
