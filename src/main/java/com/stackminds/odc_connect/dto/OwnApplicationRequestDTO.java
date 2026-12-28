package com.stackminds.odc_connect.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Candidature du participant connecté : son identifiant vient du jeton. */
public record OwnApplicationRequestDTO(
		@NotNull(message = "L'offre est obligatoire") Long offerId,
		@Size(max = 5000, message = "La lettre de motivation ne doit pas dépasser 5000 caractères")
		String coverLetter) {
}
