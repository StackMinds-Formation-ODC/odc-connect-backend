package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.AccountDecisionRequestDTO;
import com.stackminds.odc_connect.dto.AdminRequestDTO;
import com.stackminds.odc_connect.dto.AdminResponseDTO;
import com.stackminds.odc_connect.dto.UserResponseDTO;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.AdminMapper;
import com.stackminds.odc_connect.mapper.UserMapper;
import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.model.AdminModel;
import com.stackminds.odc_connect.model.RecruiterModel;
import com.stackminds.odc_connect.model.UserModel;
import com.stackminds.odc_connect.repository.AdminRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminService {

    private final AdminRepository adminRepository;
    private final AdminMapper adminMapper;
    private final UserService userService;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AdminResponseDTO createAdmin(AdminRequestDTO requestDTO) {
        userService.checkEmailAvailable(requestDTO.getEmail());
        userService.checkPhoneAvailable(requestDTO.getPhone());
        AdminModel admin = adminMapper.toEntity(requestDTO);
        admin.setPassword_hash(passwordEncoder.encode(requestDTO.getPassword()));
        return adminMapper.toResponseDTO(adminRepository.save(admin));
    }

    public List<AdminResponseDTO> getAllAdmins() {
        return adminRepository.findAll().stream().map(adminMapper::toResponseDTO).toList();
    }

    @Transactional
    public void deleteAdmin(Long id) {
        adminRepository.delete(getAdminEntityById(id));
    }

    @Transactional
    public AdminResponseDTO updateAdmin(Long id, AdminRequestDTO requestDTO) {
        AdminModel admin = getAdminEntityById(id);
        if (!admin.getEmail().equals(requestDTO.getEmail())) {
            userService.checkEmailAvailable(requestDTO.getEmail());
        }
        if (!admin.getPhone().equals(requestDTO.getPhone())) {
            userService.checkPhoneAvailable(requestDTO.getPhone());
        }
        adminMapper.updateEntity(requestDTO, admin);
        admin.setPassword_hash(passwordEncoder.encode(requestDTO.getPassword()));
        return adminMapper.toResponseDTO(adminRepository.save(admin));
    }

    /** Valide, suspend ou réactive le compte d'un utilisateur et trace la décision. */
    @Transactional
    public UserResponseDTO decideAccount(Long adminId, Long userId, AccountDecisionRequestDTO requestDTO) {
        AdminModel admin = getAdminEntityById(adminId);
        UserModel user = userService.getUserEntityById(userId);
        if (requestDTO.getStatus() == AccountStatusEnum.PENDING) {
            throw new IllegalArgumentException("Un compte ne peut pas être remis en attente");
        }
        if (user.getId().equals(admin.getId())) {
            throw new IllegalArgumentException("Vous ne pouvez pas changer le statut de votre propre compte");
        }
        if (requestDTO.getStatus() == AccountStatusEnum.REJECTED) {
            checkRejection(user, requestDTO.getComment());
        }
        user.setStatus(requestDTO.getStatus());
        user.setValidated_by(admin);
        user.setValidated_at(LocalDateTime.now());
        user.setValidation_comment(requestDTO.getComment());
        if (Hibernate.unproxy(user) instanceof RecruiterModel recruiter) {
            recruiter.setIs_approved(requestDTO.getStatus() == AccountStatusEnum.APPROVED);
        }
        return userMapper.toResponseDTO(user);
    }

    /** Seule une demande en attente peut être refusée, et toujours avec un motif. */
    private static void checkRejection(UserModel user, String comment) {
        if (user.getStatus() != AccountStatusEnum.PENDING) {
            throw new IllegalArgumentException("Seul un compte en attente peut être refusé");
        }
        if (comment == null || comment.isBlank()) {
            throw new IllegalArgumentException("Le motif du refus est obligatoire");
        }
    }

    public AdminResponseDTO getAdminById(Long id) {
        return adminMapper.toResponseDTO(getAdminEntityById(id));
    }

    public AdminModel getAdminEntityById(Long id) {
        return adminRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Administrateur introuvable avec id=" + id));
    }
}
