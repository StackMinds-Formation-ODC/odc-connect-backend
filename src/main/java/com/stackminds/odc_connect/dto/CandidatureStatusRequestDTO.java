package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.CandidatureStatusEnum;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidatureStatusRequestDTO {

    @NotNull(message = "Le statut est obligatoire")
    private CandidatureStatusEnum status;
}
