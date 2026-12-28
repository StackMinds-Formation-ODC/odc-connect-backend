package com.stackminds.odc_connect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Connexion par e-mail ou téléphone. */
public record LoginRequestDTO(
		@NotBlank(message = "L'identifiant est obligatoire") @Size(max = 254) String identifier,
		@NotBlank(message = "Le mot de passe est obligatoire") @Size(max = 72) String password) {
}
