package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.LanguageLevelEnum;

public record LangageSpokeResponseDTO(Long id, String name, LanguageLevelEnum level) {
}
