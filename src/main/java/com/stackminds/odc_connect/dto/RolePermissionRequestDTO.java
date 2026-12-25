package com.stackminds.odc_connect.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RolePermissionRequestDTO {

    @NotNull(message = "Le rôle est obligatoire")
    private Long roleId;

    @NotNull(message = "La permission est obligatoire")
    private Long permissionId;
}
