package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.AccountStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantResponseDTO {
	private Long id;
	private String phone;
	private String email;
	private AccountStatusEnum status;
	private LocalDateTime createdAt;
	private String matriculeOdc;
	private String firstName;
	private String lastName;
	private String bio;
	private String cvPdfUrl;
	private Integer completionScore;
	private List<ParticipantSkillResponseDTO> skills;
}
