package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.PhoneNumbers;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Informations qu'un administrateur modifie sur son propre compte ; le mot de passe a sa propre route. */
public record AdminAccountRequestDTO(
		@NotBlank(message = "Le prénom est obligatoire") @Size(max = 100) String firstName,
		@NotBlank(message = "Le nom est obligatoire") @Size(max = 100) String lastName,
		@NotBlank(message = "L'email est obligatoire") @Email(message = "L'email n'est pas valide")
		@Size(max = 254) String email,
		@NotBlank(message = "Le téléphone est obligatoire")
		@Pattern(regexp = "^\\+?[0-9]{8,19}$", message = "Le téléphone n'est pas valide") String phone) {

	public AdminAccountRequestDTO {
		firstName = firstName == null ? null : firstName.trim();
		lastName = lastName == null ? null : lastName.trim();
		email = email == null ? null : email.trim();
		phone = PhoneNumbers.normalize(phone);
	}
}
