package com.stackminds.odc_connect.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Niveau : 1 débutant, 2 intermédiaire, 3 avancé. */
public record OwnSkillRequestDTO(
		@NotBlank(message = "La compétence est obligatoire") @Size(max = 100) String name,
		@NotNull(message = "Le niveau est obligatoire") @Min(1) @Max(3) Integer level,
		@Min(0) @Max(60) Integer yearsExperience) {
}
