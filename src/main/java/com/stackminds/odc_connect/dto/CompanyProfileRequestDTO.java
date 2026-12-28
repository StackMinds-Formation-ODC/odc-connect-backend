package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.PhoneNumbers;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Ce que l'entreprise modifie elle-même ; son nom sert d'identifiant et reste fixé par l'administrateur. */
public record CompanyProfileRequestDTO(
		@NotBlank(message = "L'email est obligatoire")
		@Email(message = "L'email n'est pas valide")
		@Size(max = 254, message = "L'email ne doit pas dépasser 254 caractères")
		String email,

		@NotBlank(message = "Le téléphone est obligatoire")
		@Pattern(regexp = "^\\+?[0-9]{8,19}$", message = "Le téléphone n'est pas valide")
		String phone,

		@Size(max = 100, message = "Le secteur ne doit pas dépasser 100 caractères")
		String sector,

		@Size(max = 255, message = "Le site web ne doit pas dépasser 255 caractères")
		@Pattern(regexp = "^$|^https?://\\S+$", message = "Le site web doit commencer par http:// ou https://")
		String website) {

	public CompanyProfileRequestDTO {
		phone = PhoneNumbers.normalize(phone);
	}
}
