package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.OfferPresenceTypeEnum;
import com.stackminds.odc_connect.model.OfferTypeEnum;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OfferRequestDTO {

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 200, message = "Le titre ne doit pas dépasser 200 caractères")
    private String title;

    @NotBlank(message = "La description est obligatoire")
    @Size(max = 5000, message = "La description ne doit pas dépasser 5000 caractères")
    private String description;

    @NotNull(message = "Le type est obligatoire")
    private OfferTypeEnum type;

    @NotNull(message = "Le mode de présence est obligatoire")
    private OfferPresenceTypeEnum presenceType;

    @NotBlank(message = "La ville est obligatoire")
    @Size(max = 100, message = "La ville ne doit pas dépasser 100 caractères")
    private String city;

    @NotNull(message = "La date limite est obligatoire")
    @FutureOrPresent(message = "La date limite est dépassée")
    private LocalDate deadline;
}
