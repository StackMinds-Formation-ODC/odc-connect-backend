package com.stackminds.odc_connect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record OtpVerificationRequestDTO(
		@NotBlank(message = "Le téléphone est obligatoire")
		@Pattern(regexp = "^\\+?[0-9]{8,19}$", message = "Le téléphone n'est pas valide")
		String phone,
		@NotBlank(message = "Le code est obligatoire")
		@Pattern(regexp = "^[0-9]{6}$", message = "Le code doit contenir 6 chiffres")
		String code) {
}
