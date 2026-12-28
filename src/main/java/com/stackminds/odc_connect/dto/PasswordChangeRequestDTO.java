package com.stackminds.odc_connect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Changement de son propre mot de passe. */
public record PasswordChangeRequestDTO(
		@NotBlank(message = "Le mot de passe actuel est obligatoire") @Size(max = 72) String currentPassword,
		@NotBlank(message = "Le nouveau mot de passe est obligatoire")
		@Size(min = 8, max = 72, message = "Le mot de passe doit contenir entre 8 et 72 caractères")
		String newPassword) {
}
