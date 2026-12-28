package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.InterestEnum;
import java.util.List;

/** Profil d'un candidat, visible par la seule entreprise à laquelle il a postulé. */
public record CandidateProfileDTO(CandidateSummaryDTO application, String coverLetter, Contacts contacts, String bio,
		List<InterestEnum> centerOfInterest, boolean hasPhoto, boolean hasCv, Background background) {

	public record Contacts(String phone, String email, String city, String whatsappPhone, String githubUrl,
			String linkedinUrl) {
	}

	public record Background(List<OwnSkillResponseDTO> skills, List<ExperienceResponseDTO> experiences,
			List<FormationResponseDTO> formations, List<ProjectResponseDTO> projects,
			List<LangageSpokeResponseDTO> languages) {
	}
}
