package com.stackminds.odc_connect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/** Offre déposée par une entreprise : au moins une compétence, sans quoi elle ne pourrait pas être publiée. */
@Getter
@Setter
@NoArgsConstructor
public class CompanyOfferRequestDTO extends OfferRequestDTO {

	@NotEmpty(message = "Indiquez au moins une compétence")
	@Size(max = 10, message = "Une offre ne peut pas demander plus de 10 compétences")
	private List<@NotBlank(message = "Une compétence est vide")
	@Size(max = 100, message = "Une compétence ne doit pas dépasser 100 caractères") String> skills;
}
