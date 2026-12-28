package com.stackminds.odc_connect.mapper;

import com.stackminds.odc_connect.dto.CandidateProfileDTO;
import com.stackminds.odc_connect.dto.CandidateSummaryDTO;
import com.stackminds.odc_connect.model.ApplicationModel;
import com.stackminds.odc_connect.model.InterestEnum;
import com.stackminds.odc_connect.model.ParticipantModel;
import org.springframework.stereotype.Component;

@Component
public class CandidateMapper {

	public CandidateSummaryDTO toSummary(ApplicationModel application) {
		ParticipantModel participant = application.getParticipant();
		return new CandidateSummaryDTO(application.getId(), application.getOffer().getId(),
				application.getOffer().getTitle(), participant.getFirst_name(), participant.getLast_name(),
				participant.getJob(), application.getApplied_at(), application.getStatus(),
				ApplicationMapper.toInterview(application));
	}

	public CandidateProfileDTO toProfile(ApplicationModel application, CandidateProfileDTO.Background background) {
		ParticipantModel participant = application.getParticipant();
		return new CandidateProfileDTO(
				toSummary(application),
				application.getCover_letter(),
				new CandidateProfileDTO.Contacts(participant.getPhone(), participant.getEmail(), participant.getCity(),
						participant.getWhatsapp_phone(), participant.getGithub_url(), participant.getLinkedin_url()),
				participant.getBio(),
				InterestEnum.parse(participant.getCenter_of_interest()),
				participant.getPhoto_url() != null,
				participant.getCv_pdf_url() != null,
				background);
	}
}
