package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.LanguageLevelEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LangageSpokeRequestDTO(
		@NotBlank(message = "La langue est obligatoire") @Size(max = 50) String name,
		@NotNull(message = "Le niveau est obligatoire") LanguageLevelEnum level) {
}
