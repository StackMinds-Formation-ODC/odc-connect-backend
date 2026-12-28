package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.InterestEnum;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Objects;

/** Ce qu'un participant modifie lui-même ; le numéro, prouvé par OTP, n'en fait pas partie. */
public record OwnProfileRequestDTO(
		@NotBlank(message = "Le prénom est obligatoire") @Size(max = 100) String firstName,
		@NotBlank(message = "Le nom est obligatoire") @Size(max = 100) String lastName,
		@NotBlank(message = "L'email est obligatoire") @Email(message = "L'email n'est pas valide") @Size(max = 254)
		String email,
		@Size(max = 2000, message = "La présentation ne doit pas dépasser 2000 caractères") String bio,
		@Size(max = 150, message = "Le titre ne doit pas dépasser 150 caractères") String job,
		@Size(max = 100, message = "La ville ne doit pas dépasser 100 caractères") String city,
		@Size(max = InterestEnum.MAX_PER_PARTICIPANT, message = "Choisissez 3 centres d'intérêt au maximum")
		List<InterestEnum> centerOfInterest,
		@Pattern(regexp = "^\\+?[0-9 ]{8,20}$", message = "Le numéro WhatsApp n'est pas valide") String whatsappPhone,
		@Size(max = 255) @Pattern(regexp = Inputs.WEB_URL, message = "L'adresse GitHub n'est pas valide")
		String githubUrl,
		@Size(max = 255) @Pattern(regexp = Inputs.WEB_URL, message = "L'adresse LinkedIn n'est pas valide")
		String linkedinUrl) {

	public OwnProfileRequestDTO {
		firstName = Inputs.text(firstName);
		lastName = Inputs.text(lastName);
		email = Inputs.text(email);
		bio = Inputs.text(bio);
		job = Inputs.text(job);
		city = Inputs.text(city);
		centerOfInterest = centerOfInterest == null
				? List.of()
				: centerOfInterest.stream().filter(Objects::nonNull).distinct().toList();
		whatsappPhone = Inputs.text(whatsappPhone);
		githubUrl = Inputs.url(githubUrl);
		linkedinUrl = Inputs.url(linkedinUrl);
	}
}
