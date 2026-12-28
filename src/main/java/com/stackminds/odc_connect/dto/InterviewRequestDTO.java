package com.stackminds.odc_connect.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/** Convocation saisie par l'entreprise ; le message est facultatif. */
public record InterviewRequestDTO(
		@NotNull(message = "La date de l'entretien est obligatoire")
		@Future(message = "La date de l'entretien doit être à venir")
		LocalDateTime at,
		@NotBlank(message = "Le lieu de l'entretien est obligatoire")
		@Size(max = 255, message = "Le lieu ne doit pas dépasser 255 caractères")
		String location,
		@Size(max = 2000, message = "Le message ne doit pas dépasser 2000 caractères")
		String message) {
}
