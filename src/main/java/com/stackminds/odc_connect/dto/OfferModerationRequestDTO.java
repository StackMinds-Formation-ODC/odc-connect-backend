package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.OfferStatusEnum;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Décision de modération : PUBLISHED ou REJECTED.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OfferModerationRequestDTO {

    @NotNull(message = "La décision est obligatoire")
    private OfferStatusEnum status;

    @Size(max = 500, message = "Le motif ne doit pas dépasser 500 caractères")
    private String comment;
}
