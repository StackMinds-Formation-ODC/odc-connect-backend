package com.stackminds.odc_connect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Données de création ou de mise à jour d'une compétence du référentiel.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SkillRequestDTO {

	@NotBlank(message = "Le nom de la compétence est obligatoire")
	@Size(max = 100, message = "Le nom de la compétence ne doit pas dépasser 100 caractères")
	private String name;

	@Size(max = 100, message = "La catégorie ne doit pas dépasser 100 caractères")
	private String category;
}
