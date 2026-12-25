package com.stackminds.odc_connect.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OfferSkillRequestDTO {

    @NotNull(message = "L'offre est obligatoire")
    private Long offerId;

    @NotNull(message = "La compétence est obligatoire")
    private Long skillId;

    @NotNull(message = "Le caractère obligatoire est obligatoire")
    private Boolean required;

    @Min(value = 1, message = "Le niveau minimal doit être au moins 1")
    private Integer minLevel;
}
