package com.stackminds.odc_connect.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegistrationRequestDTO(
		@NotBlank(message = "La vérification du numéro est obligatoire") String verificationToken,
		@NotNull(message = "Les informations du participant sont obligatoires") @Valid
		ParticipantRequestDTO participant) {
}
