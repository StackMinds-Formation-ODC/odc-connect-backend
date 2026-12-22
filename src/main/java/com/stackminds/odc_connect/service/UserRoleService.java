package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.UserRoleRequestDTO;
import com.stackminds.odc_connect.dto.UserRoleResponseDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.UserRoleMapper;
import com.stackminds.odc_connect.model.RoleModel;
import com.stackminds.odc_connect.model.UserModel;
import com.stackminds.odc_connect.model.UserRoleModel;
import com.stackminds.odc_connect.repository.UserRoleRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Attribution et retrait des rôles des utilisateurs.
 * Une attribution ne se modifie pas : on la retire puis on en crée une autre.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserRoleService {

    private final UserRoleRepository userRoleRepository;
    private final UserRoleMapper userRoleMapper;
    private final UserService userService;
    // À remplacer par RoleRepository quand la couche Role existera.
    private final EntityManager entityManager;

    @Transactional
    public UserRoleResponseDTO assignRole(UserRoleRequestDTO requestDTO) {
        UserModel user = userService.getUserEntityById(requestDTO.getUserId());
        RoleModel role = entityManager.find(RoleModel.class, requestDTO.getRoleId());
        if (role == null) {
            throw new ResourceNotFoundException("Rôle introuvable avec id=" + requestDTO.getRoleId());
        }
        if (userRoleRepository.existsByUserIdAndRoleId(user.getId(), role.getId())) {
            throw new DuplicateResourceException("Cet utilisateur possède déjà ce rôle");
        }
        UserRoleModel saved = userRoleRepository.save(userRoleMapper.toEntity(user, role));
        return userRoleMapper.toResponseDTO(saved);
    }

    public List<UserRoleResponseDTO> getRolesByUser(Long userId) {
        userService.getUserEntityById(userId);
        return userRoleRepository.findByUserId(userId)
                .stream()
                .map(userRoleMapper::toResponseDTO)
                .toList();
    }

    public UserRoleResponseDTO getUserRoleById(Long id) {
        return userRoleMapper.toResponseDTO(getUserRoleEntityById(id));
    }

    @Transactional
    public void removeRole(Long id) {
        userRoleRepository.delete(getUserRoleEntityById(id));
    }

    private UserRoleModel getUserRoleEntityById(Long id) {
        return userRoleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Attribution de rôle introuvable avec id=" + id));
    }
}
