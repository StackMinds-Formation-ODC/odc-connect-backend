package com.stackminds.odc_connect.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.UserRoleRequestDTO;
import com.stackminds.odc_connect.dto.UserRoleResponseDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.UserRoleMapper;
import com.stackminds.odc_connect.model.RoleModel;
import com.stackminds.odc_connect.model.UserModel;
import com.stackminds.odc_connect.model.UserRoleModel;
import com.stackminds.odc_connect.repository.UserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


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
    private final RoleService roleService;

    @Transactional
    public UserRoleResponseDTO assignRole(UserRoleRequestDTO requestDTO) {
        UserModel user = userService.getUserEntityById(requestDTO.getUserId());
        RoleModel role = roleService.getRoleEntityById(requestDTO.getRoleId());
        if (userRoleRepository.existsByUserIdAndRoleId(user.getId(), role.getId())) {
            throw new DuplicateResourceException("Cet utilisateur possède déjà ce rôle");
        }
        UserRoleModel saved = userRoleRepository.save(userRoleMapper.toEntity(user, role));
        return userRoleMapper.toResponseDTO(saved);
    }

    public PageResponseDTO<UserRoleResponseDTO> getRolesByUser(Long userId, Pageable pageable) {
        userService.getUserEntityById(userId);
        return PageResponseDTO.from(userRoleRepository.findByUserId(userId, Paging.sorted(pageable, Sort.by("id")))
                .map(userRoleMapper::toResponseDTO));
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
