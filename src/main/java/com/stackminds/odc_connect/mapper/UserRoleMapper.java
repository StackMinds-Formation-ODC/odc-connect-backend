package com.stackminds.odc_connect.mapper;

import com.stackminds.odc_connect.dto.UserRoleResponseDTO;
import com.stackminds.odc_connect.model.RoleModel;
import com.stackminds.odc_connect.model.UserModel;
import com.stackminds.odc_connect.model.UserRoleModel;
import org.springframework.stereotype.Component;

@Component
public class UserRoleMapper {

    /**
     * Construit une attribution à partir des entités déjà chargées par le service.
     */
    public UserRoleModel toEntity(UserModel user, RoleModel role) {
        UserRoleModel userRole = new UserRoleModel();
        userRole.setUser(user);
        userRole.setRole(role);
        return userRole;
    }

    public UserRoleResponseDTO toResponseDTO(UserRoleModel userRole) {
        return UserRoleResponseDTO.builder()
                .id(userRole.getId())
                .userId(userRole.getUser().getId())
                .roleId(userRole.getRole().getId())
                .roleName(userRole.getRole().getName())
                .assignedById(userRole.getAssigned_by() != null ? userRole.getAssigned_by().getId() : null)
                .assignedAt(userRole.getAssigned_at())
                .build();
    }
}
