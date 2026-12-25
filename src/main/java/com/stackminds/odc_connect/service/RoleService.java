package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.RoleRequestDTO;
import com.stackminds.odc_connect.dto.RoleResponseDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.RoleMapper;
import com.stackminds.odc_connect.model.RoleModel;
import com.stackminds.odc_connect.repository.RoleRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoleService {

    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;

    @Transactional
    public RoleResponseDTO createRole(RoleRequestDTO requestDTO) {
        checkNameAvailable(requestDTO.getName());
        return roleMapper.toResponseDTO(roleRepository.save(roleMapper.toEntity(requestDTO)));
    }

    public List<RoleResponseDTO> getAllRoles() {
        return roleRepository.findAll().stream().map(roleMapper::toResponseDTO).toList();
    }

    @Transactional
    public RoleResponseDTO updateRole(Long id, RoleRequestDTO requestDTO) {
        RoleModel role = getRoleEntityById(id);
        if (!role.getName().equals(requestDTO.getName())) {
            checkNameAvailable(requestDTO.getName());
        }
        roleMapper.updateEntity(requestDTO, role);
        return roleMapper.toResponseDTO(roleRepository.save(role));
    }

    @Transactional
    public void deleteRole(Long id) {
        roleRepository.delete(getRoleEntityById(id));
    }

    private void checkNameAvailable(String name) {
        if (roleRepository.existsByName(name)) {
            throw new DuplicateResourceException("Ce rôle existe déjà : " + name);
        }
    }

    public RoleResponseDTO getRoleById(Long id) {
        return roleMapper.toResponseDTO(getRoleEntityById(id));
    }

    public RoleModel getRoleEntityById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rôle introuvable avec id=" + id));
    }
}
