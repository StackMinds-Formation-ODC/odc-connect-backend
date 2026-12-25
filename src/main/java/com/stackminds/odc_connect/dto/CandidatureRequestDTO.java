package com.stackminds.odc_connect.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidatureRequestDTO {

    @NotNull(message = "Le participant est obligatoire")
    private Long participantId;

    @NotNull(message = "L'offre est obligatoire")
    private Long offerId;

    @Size(max = 5000, message = "La lettre de motivation ne doit pas dépasser 5000 caractères")
    private String coverLetter;
}
