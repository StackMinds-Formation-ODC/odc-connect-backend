package com.stackminds.odc_connect.mapper;

import com.stackminds.odc_connect.dto.SkillRequestDTO;
import com.stackminds.odc_connect.dto.SkillResponseDTO;
import com.stackminds.odc_connect.model.SkillModel;
import org.springframework.stereotype.Component;

@Component
public class SkillMapper {

    public SkillModel toEntity(SkillRequestDTO dto) {
        SkillModel skill = new SkillModel();
        updateEntity(dto, skill);
        return skill;
    }

    public void updateEntity(SkillRequestDTO dto, SkillModel skill) {
        skill.setName(dto.getName());
        skill.setCategory(dto.getCategory());
    }

    public SkillResponseDTO toResponseDTO(SkillModel skill) {
        return SkillResponseDTO.builder()
                .id(skill.getId())
                .name(skill.getName())
                .category(skill.getCategory())
                .build();
    }
}
