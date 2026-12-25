package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.AccountStatusEnum;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Décision d'un administrateur sur un compte.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountDecisionRequestDTO {

    @NotNull(message = "Le statut est obligatoire")
    private AccountStatusEnum status;

    @Size(max = 500, message = "Le commentaire ne doit pas dépasser 500 caractères")
    private String comment;
}
