package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.ExperienceTypeEnum;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record ExperienceRequestDTO(
		@NotNull(message = "Le type est obligatoire") ExperienceTypeEnum type,
		@NotBlank(message = "Le titre est obligatoire") @Size(max = 150) String title,
		@Size(max = 150) String organization,
		@Size(max = 150) String location,
		@NotNull(message = "La date de début est obligatoire") LocalDate startDate,
		LocalDate endDate,
		@Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères") String description) {

	@AssertTrue(message = "La date de fin précède la date de début")
	public boolean isPeriodValid() {
		return startDate == null || endDate == null || !endDate.isBefore(startDate);
	}
}
