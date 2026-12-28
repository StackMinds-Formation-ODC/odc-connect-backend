package com.stackminds.odc_connect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record OtpRequestDTO(
		@NotBlank(message = "Le téléphone est obligatoire")
		@Pattern(regexp = "^\\+?[0-9]{8,19}$", message = "Le téléphone n'est pas valide")
		String phone) {
}
