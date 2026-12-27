package com.stackminds.odc_connect.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Niveau et expérience déclarés par un participant pour une compétence
 * (la compétence est désignée dans l'URL).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantSkillRequestDTO {

	@NotNull(message = "Le niveau est obligatoire")
	@Min(value = 1, message = "Le niveau doit être compris entre 1 et 5")
	@Max(value = 5, message = "Le niveau doit être compris entre 1 et 5")
	private Integer level;

	@NotNull(message = "Les années d'expérience sont obligatoires")
	@Min(value = 0, message = "Les années d'expérience ne peuvent pas être négatives")
	@Max(value = 60, message = "Les années d'expérience ne doivent pas dépasser 60")
	private Integer yearsExperience;
}
