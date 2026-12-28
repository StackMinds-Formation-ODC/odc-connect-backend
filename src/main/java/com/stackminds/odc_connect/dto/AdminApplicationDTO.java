package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.ApplicationStatusEnum;
import com.stackminds.odc_connect.model.OfferTypeEnum;
import java.time.LocalDateTime;

/** Candidature vue par l'administrateur : qui a postulé, à quoi, et où elle en est. */
public record AdminApplicationDTO(Long id, String participantName, String phone, String email, String offerTitle,
        OfferTypeEnum offerType, String companyName, LocalDateTime appliedAt, ApplicationStatusEnum status,
        String coverLetter) {
}
