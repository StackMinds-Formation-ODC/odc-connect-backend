package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.ApplicationStatusEnum;
import java.time.LocalDateTime;

/** Candidature reçue par une entreprise, telle qu'affichée dans sa liste. */
public record CandidateSummaryDTO(Long id, Long offerId, String offerTitle, String firstName, String lastName,
		String job, LocalDateTime appliedAt, ApplicationStatusEnum status, InterviewDTO interview) {
}
