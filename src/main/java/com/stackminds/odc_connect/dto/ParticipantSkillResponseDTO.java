package com.stackminds.odc_connect.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantSkillResponseDTO {
	private Long skillId;
	private String skillName;
	private String category;
	private Integer level;
	private Integer yearsExperience;
}
