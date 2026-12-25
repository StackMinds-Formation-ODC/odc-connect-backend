package com.stackminds.odc_connect.dto;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RolePermissionResponseDTO {

    private Long id;
    private Long roleId;
    private Long permissionId;
    private String permissionCode;
    private LocalDateTime grantedAt;
}
