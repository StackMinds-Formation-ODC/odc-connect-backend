package com.stackminds.odc_connect.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record FormationRequestDTO(
		@NotBlank(message = "Le diplôme est obligatoire") @Size(max = 150) String degree,
		@NotBlank(message = "L'établissement est obligatoire") @Size(max = 150) String school,
		@NotNull(message = "L'année de début est obligatoire") @Min(1950) @Max(2100) Integer startYear,
		@Min(1950) @Max(2100) Integer endYear,
		@Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères") String description) {

	@AssertTrue(message = "L'année de fin précède l'année de début")
	public boolean isPeriodValid() {
		return startYear == null || endYear == null || endYear >= startYear;
	}
}
