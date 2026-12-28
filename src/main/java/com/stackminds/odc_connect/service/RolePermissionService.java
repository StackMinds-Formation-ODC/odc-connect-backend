package com.stackminds.odc_connect.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.RolePermissionRequestDTO;
import com.stackminds.odc_connect.dto.RolePermissionResponseDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.RolePermissionMapper;
import com.stackminds.odc_connect.model.PermissionModel;
import com.stackminds.odc_connect.model.RoleModel;
import com.stackminds.odc_connect.model.RolePermissionModel;
import com.stackminds.odc_connect.repository.RolePermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RolePermissionService {

    private final RolePermissionRepository rolePermissionRepository;
    private final RolePermissionMapper rolePermissionMapper;
    private final RoleService roleService;
    private final PermissionService permissionService;

    @Transactional
    public RolePermissionResponseDTO grantPermission(RolePermissionRequestDTO requestDTO) {
        RoleModel role = roleService.getRoleEntityById(requestDTO.getRoleId());
        PermissionModel permission = permissionService.getPermissionEntityById(requestDTO.getPermissionId());
        if (rolePermissionRepository.existsByRoleIdAndPermissionId(role.getId(), permission.getId())) {
            throw new DuplicateResourceException("Ce rôle possède déjà cette permission");
        }
        RolePermissionModel saved = rolePermissionRepository.save(rolePermissionMapper.toEntity(role, permission));
        return rolePermissionMapper.toResponseDTO(saved);
    }

    public PageResponseDTO<RolePermissionResponseDTO> getPermissionsByRole(Long roleId, Pageable pageable) {
        roleService.getRoleEntityById(roleId);
        return PageResponseDTO.from(rolePermissionRepository.findByRoleId(roleId, Paging.sorted(pageable, Sort.by("id")))
                .map(rolePermissionMapper::toResponseDTO));
    }

    @Transactional
    public void revokePermission(Long id) {
        rolePermissionRepository.delete(getRolePermissionEntityById(id));
    }

    public RolePermissionResponseDTO getRolePermissionById(Long id) {
        return rolePermissionMapper.toResponseDTO(getRolePermissionEntityById(id));
    }

    public RolePermissionModel getRolePermissionEntityById(Long id) {
        return rolePermissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attribution de permission introuvable avec id=" + id));
    }
}
