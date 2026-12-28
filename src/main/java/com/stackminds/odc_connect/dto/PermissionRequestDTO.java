package com.stackminds.odc_connect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PermissionRequestDTO {

    @NotBlank(message = "Le code est obligatoire")
    @Size(max = 100, message = "Le code ne doit pas dépasser 100 caractères")
    private String code;

    @Size(max = 255, message = "La description ne doit pas dépasser 255 caractères")
    private String description;

    @NotBlank(message = "La ressource est obligatoire")
    @Size(max = 50, message = "La ressource ne doit pas dépasser 50 caractères")
    private String resource;

    @NotBlank(message = "L'action est obligatoire")
    @Size(max = 50, message = "L'action ne doit pas dépasser 50 caractères")
    private String action;
}
