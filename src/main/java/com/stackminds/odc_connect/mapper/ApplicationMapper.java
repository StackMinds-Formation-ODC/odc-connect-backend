package com.stackminds.odc_connect.mapper;

import com.stackminds.odc_connect.dto.AdminApplicationDTO;
import com.stackminds.odc_connect.dto.ApplicationRequestDTO;
import com.stackminds.odc_connect.dto.ApplicationResponseDTO;
import com.stackminds.odc_connect.dto.InterviewDTO;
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

    public AdminApplicationDTO toAdminDTO(ApplicationModel c) {
        ParticipantModel participant = c.getParticipant();
        OfferModel offer = c.getOffer();
        return new AdminApplicationDTO(c.getId(),
                participant.getFirst_name() + " " + participant.getLast_name(),
                participant.getPhone(), participant.getEmail(), offer.getTitle(), offer.getType(),
                offer.getRecruiter().getCompany_name(), c.getApplied_at(), c.getStatus(), c.getCover_letter());
    }

    public ApplicationResponseDTO toResponseDTO(ApplicationModel c) {
        return ApplicationResponseDTO.builder()
                .id(c.getId())
                .participantId(c.getParticipant().getId())
                .offerId(c.getOffer().getId())
                .offerTitle(c.getOffer().getTitle())
                .offerType(c.getOffer().getType())
                .companyName(c.getOffer().getRecruiter().getCompany_name())
                .appliedAt(c.getApplied_at())
                .status(c.getStatus())
                .coverLetter(c.getCover_letter())
                .interview(toInterview(c))
                .cancellable(c.isCancellable())
                .build();
    }

    public static InterviewDTO toInterview(ApplicationModel c) {
        return c.getInterview_at() == null ? null
                : new InterviewDTO(c.getInterview_at(), c.getInterview_location(), c.getInterview_message());
    }
}
