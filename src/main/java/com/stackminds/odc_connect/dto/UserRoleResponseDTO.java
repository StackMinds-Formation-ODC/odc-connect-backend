package com.stackminds.odc_connect.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRoleResponseDTO {
    private Long id;
    private Long userId;
    private Long roleId;
    private String roleName;
    private Long assignedById;
    private LocalDateTime assignedAt;
}
