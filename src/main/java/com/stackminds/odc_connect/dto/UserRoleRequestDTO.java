package com.stackminds.odc_connect.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Attribution d'un rôle à un utilisateur.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserRoleRequestDTO {

    @NotNull(message = "L'utilisateur est obligatoire")
    private Long userId;

    @NotNull(message = "Le rôle est obligatoire")
    private Long roleId;
}
