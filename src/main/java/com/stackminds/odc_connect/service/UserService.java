package com.stackminds.odc_connect.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.UserRequestDTO;
import com.stackminds.odc_connect.dto.UserResponseDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.UserMapper;
import com.stackminds.odc_connect.model.ParticipantModel;
import com.stackminds.odc_connect.model.UserModel;
import com.stackminds.odc_connect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


/**
 * Logique métier commune à tous les utilisateurs.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final VivierService vivierService;

    public PageResponseDTO<UserResponseDTO> getAllUsers(Pageable pageable) {
        return PageResponseDTO.from(userRepository.findAll(Paging.sorted(pageable, Sort.by("id")))
                .map(userMapper::toResponseDTO));
    }

    public UserResponseDTO getUserById(Long id) {
        return userMapper.toResponseDTO(getUserEntityById(id));
    }

    public UserModel getUserEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Utilisateur introuvable avec id=" + id));
    }

    @Transactional
    public UserResponseDTO updateUser(Long id, UserRequestDTO requestDTO) {
        UserModel user = getUserEntityById(id);
        if (!user.getEmail().equals(requestDTO.getEmail())) {
            checkEmailAvailable(requestDTO.getEmail());
        }
        boolean phoneChanged = !user.getPhone().equals(requestDTO.getPhone());
        if (phoneChanged) {
            checkPhoneAvailable(requestDTO.getPhone());
        }
        userMapper.updateEntity(requestDTO, user);
        if (phoneChanged && user instanceof ParticipantModel participant) {
            vivierService.link(participant);
        }
        user.setPassword_hash(passwordEncoder.encode(requestDTO.getPassword()));
        return userMapper.toResponseDTO(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        userRepository.delete(getUserEntityById(id));
    }

    public void checkEmailAvailable(String email) {
        if (userRepository.existsByEmailAndClosedAtIsNull(email)) {
            throw new DuplicateResourceException("Un utilisateur avec cet email existe déjà : " + email);
        }
    }

    public void checkPhoneAvailable(String phone) {
        if (userRepository.existsByPhoneAndClosedAtIsNull(phone)) {
            throw new DuplicateResourceException("Un utilisateur avec ce téléphone existe déjà : " + phone);
        }
    }
}
