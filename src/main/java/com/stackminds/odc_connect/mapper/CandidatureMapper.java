package com.stackminds.odc_connect.mapper;

import com.stackminds.odc_connect.dto.CandidatureRequestDTO;
import com.stackminds.odc_connect.dto.CandidatureResponseDTO;
import com.stackminds.odc_connect.model.CandidatureModel;
import com.stackminds.odc_connect.model.OfferModel;
import com.stackminds.odc_connect.model.ParticipantModel;
import org.springframework.stereotype.Component;

@Component
public class CandidatureMapper {

    public CandidatureModel toEntity(CandidatureRequestDTO dto, ParticipantModel participant, OfferModel offer) {
        CandidatureModel candidature = new CandidatureModel();
        candidature.setParticipant(participant);
        candidature.setOffer(offer);
        candidature.setCover_letter(dto.getCoverLetter());
        return candidature;
    }

    public CandidatureResponseDTO toResponseDTO(CandidatureModel c) {
        return CandidatureResponseDTO.builder()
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
