package com.stackminds.odc_connect.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.PermissionRequestDTO;
import com.stackminds.odc_connect.dto.PermissionResponseDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.PermissionMapper;
import com.stackminds.odc_connect.model.PermissionModel;
import com.stackminds.odc_connect.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final PermissionMapper permissionMapper;

    @Transactional
    public PermissionResponseDTO createPermission(PermissionRequestDTO requestDTO) {
        checkCodeAvailable(requestDTO.getCode());
        return permissionMapper.toResponseDTO(permissionRepository.save(permissionMapper.toEntity(requestDTO)));
    }

    public PageResponseDTO<PermissionResponseDTO> getAllPermissions(Pageable pageable) {
        return PageResponseDTO.from(permissionRepository.findAll(Paging.sorted(pageable, Sort.by("id")))
                .map(permissionMapper::toResponseDTO));
    }

    @Transactional
    public PermissionResponseDTO updatePermission(Long id, PermissionRequestDTO requestDTO) {
        PermissionModel permission = getPermissionEntityById(id);
        if (!permission.getCode().equals(requestDTO.getCode())) {
            checkCodeAvailable(requestDTO.getCode());
        }
        permissionMapper.updateEntity(requestDTO, permission);
        return permissionMapper.toResponseDTO(permissionRepository.save(permission));
    }

    @Transactional
    public void deletePermission(Long id) {
        permissionRepository.delete(getPermissionEntityById(id));
    }

    private void checkCodeAvailable(String code) {
        if (permissionRepository.existsByCode(code)) {
            throw new DuplicateResourceException("Cette permission existe déjà : " + code);
        }
    }

    public PermissionResponseDTO getPermissionById(Long id) {
        return permissionMapper.toResponseDTO(getPermissionEntityById(id));
    }

    public PermissionModel getPermissionEntityById(Long id) {
        return permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission introuvable avec id=" + id));
    }
}
