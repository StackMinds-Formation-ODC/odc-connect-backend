package com.stackminds.odc_connect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Mise à jour du profil d'un participant. Le matricule ODC n'est pas modifiable ;
 * l'e-mail, le téléphone et le mot de passe se changent via /api/users.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantProfileRequestDTO {

	@NotBlank(message = "Le prénom est obligatoire")
	@Size(max = 100, message = "Le prénom ne doit pas dépasser 100 caractères")
	private String firstName;

	@NotBlank(message = "Le nom est obligatoire")
	@Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères")
	private String lastName;

	@Size(max = 2000, message = "La bio ne doit pas dépasser 2000 caractères")
	private String bio;

	@Size(max = 500, message = "L'adresse du CV ne doit pas dépasser 500 caractères")
	private String cvPdfUrl;
}
