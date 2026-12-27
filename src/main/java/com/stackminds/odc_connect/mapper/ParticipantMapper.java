package com.stackminds.odc_connect.mapper;

import com.stackminds.odc_connect.dto.ParticipantProfileRequestDTO;
import com.stackminds.odc_connect.dto.ParticipantRequestDTO;
import com.stackminds.odc_connect.dto.ParticipantResponseDTO;
import com.stackminds.odc_connect.dto.ParticipantSkillResponseDTO;
import com.stackminds.odc_connect.model.ParticipantModel;
import com.stackminds.odc_connect.model.ParticipantSkillModel;
import org.springframework.stereotype.Component;

@Component
public class ParticipantMapper {

	/**
	 * Convertit un DTO d'inscription en entité JPA (le mot de passe est haché par le service).
	 */
	public ParticipantModel toEntity(ParticipantRequestDTO dto) {
		ParticipantModel participant = new ParticipantModel(dto.getMatriculeOdc(), dto.getFirstName(), dto.getLastName());
		participant.setPhone(dto.getPhone());
		participant.setEmail(dto.getEmail());
		participant.updateProfile(dto.getFirstName(), dto.getLastName(), dto.getBio());
		participant.changeCv(dto.getCvPdfUrl());
		return participant;
	}

	public void updateProfile(ParticipantProfileRequestDTO dto, ParticipantModel participant) {
		participant.updateProfile(dto.getFirstName(), dto.getLastName(), dto.getBio());
		participant.changeCv(dto.getCvPdfUrl());
	}

	public ParticipantResponseDTO toResponseDTO(ParticipantModel participant) {
		return ParticipantResponseDTO.builder()
				.id(participant.getId())
				.phone(participant.getPhone())
				.email(participant.getEmail())
				.status(participant.getStatus())
				.createdAt(participant.getCreated_at())
				.matriculeOdc(participant.getMatriculeOdc())
				.firstName(participant.getFirstName())
				.lastName(participant.getLastName())
				.bio(participant.getBio())
				.cvPdfUrl(participant.getCvPdfUrl())
				.completionScore(participant.getCompletionScore())
				.skills(participant.getParticipantSkills().stream().map(this::toSkillResponseDTO).toList())
				.build();
	}

	private ParticipantSkillResponseDTO toSkillResponseDTO(ParticipantSkillModel participantSkill) {
		return ParticipantSkillResponseDTO.builder()
				.skillId(participantSkill.getSkill().getId())
				.skillName(participantSkill.getSkill().getName())
				.category(participantSkill.getSkill().getCategory())
				.level(participantSkill.getLevel())
				.yearsExperience(participantSkill.getYearsExperience())
				.build();
	}
}
