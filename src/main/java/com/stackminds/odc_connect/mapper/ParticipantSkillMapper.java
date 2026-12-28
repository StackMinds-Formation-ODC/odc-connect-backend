package com.stackminds.odc_connect.mapper;

import com.stackminds.odc_connect.dto.ParticipantSkillRequestDTO;
import com.stackminds.odc_connect.dto.ParticipantSkillResponseDTO;
import com.stackminds.odc_connect.model.ParticipantModel;
import com.stackminds.odc_connect.model.ParticipantSkillModel;
import com.stackminds.odc_connect.model.SkillModel;
import org.springframework.stereotype.Component;

@Component
public class ParticipantSkillMapper {

    public ParticipantSkillModel toEntity(ParticipantSkillRequestDTO dto, ParticipantModel participant, SkillModel skill) {
        ParticipantSkillModel participantSkill = new ParticipantSkillModel();
        participantSkill.setParticipant(participant);
        participantSkill.setSkill(skill);
        updateEntity(dto, participantSkill);
        return participantSkill;
    }

    /** Seuls le niveau et l'expérience sont modifiables. */
    public void updateEntity(ParticipantSkillRequestDTO dto, ParticipantSkillModel participantSkill) {
        participantSkill.setLevel(dto.getLevel());
        participantSkill.setYears_experience(dto.getYearsExperience());
    }

    public ParticipantSkillResponseDTO toResponseDTO(ParticipantSkillModel ps) {
        return ParticipantSkillResponseDTO.builder()
                .id(ps.getId())
                .participantId(ps.getParticipant().getId())
                .skillId(ps.getSkill().getId())
                .skillName(ps.getSkill().getName())
                .level(ps.getLevel())
                .yearsExperience(ps.getYears_experience())
                .build();
    }
}
