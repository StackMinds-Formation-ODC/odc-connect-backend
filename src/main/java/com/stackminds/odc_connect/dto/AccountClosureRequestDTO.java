package com.stackminds.odc_connect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Résiliation de son propre compte, confirmée par le mot de passe. */
public record AccountClosureRequestDTO(
		@NotBlank(message = "Le mot de passe est obligatoire") @Size(max = 72) String password) {
}
