package com.stackminds.odc_connect.mapper;

import com.stackminds.odc_connect.dto.UserRequestDTO;
import com.stackminds.odc_connect.dto.UserResponseDTO;
import com.stackminds.odc_connect.model.UserModel;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    /**
     * Reporte les champs modifiables sur un utilisateur existant.
     * Le mot de passe est haché par le service. Pas de toEntity : UserModel est abstrait.
     */
    public void updateEntity(UserRequestDTO dto, UserModel user) {
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
    }

    /**
     * Convertit une Entité JPA en DTO de réponse (sans mot de passe).
     */
    public UserResponseDTO toResponseDTO(UserModel user) {
        return UserResponseDTO.builder()
                .id(user.getId())
                .phone(user.getPhone())
                .email(user.getEmail())
                .status(user.getStatus())
                .createdAt(user.getCreated_at())
                .validatedAt(user.getValidated_at())
                .validationComment(user.getValidation_comment())
                .validatedById(user.getValidated_by() != null ? user.getValidated_by().getId() : null)
                .build();
    }
}
