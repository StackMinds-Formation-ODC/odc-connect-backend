package com.stackminds.odc_connect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProjectRequestDTO(
		@NotBlank(message = "Le nom du projet est obligatoire") @Size(max = 150) String name,
		@Size(max = 255) String technologies,
		@Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères") String description,
		@Size(max = 500) @Pattern(regexp = Inputs.WEB_URL, message = "Le lien n'est pas valide") String url) {

	public ProjectRequestDTO {
		url = Inputs.url(url);
	}
}
