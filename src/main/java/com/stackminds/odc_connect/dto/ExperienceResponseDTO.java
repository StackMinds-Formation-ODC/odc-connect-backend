package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.ExperienceTypeEnum;
import java.time.LocalDate;

public record ExperienceResponseDTO(Long id, ExperienceTypeEnum type, String title, String organization,
		String location, LocalDate startDate, LocalDate endDate, String description) {
}
