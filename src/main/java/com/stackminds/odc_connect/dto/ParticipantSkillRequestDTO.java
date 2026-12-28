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
public class ParticipantSkillRequestDTO {

    @NotNull(message = "Le participant est obligatoire")
    private Long participantId;

    @NotNull(message = "La compétence est obligatoire")
    private Long skillId;

    @NotNull(message = "Le niveau est obligatoire")
    @Min(value = 1, message = "Le niveau doit être au moins 1")
    private Integer level;

    @NotNull(message = "Les années d'expérience sont obligatoires")
    @Min(value = 0, message = "Les années d'expérience ne peuvent pas être négatives")
    private Integer yearsExperience;
}
