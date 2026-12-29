package com.stackminds.odc_connect.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.AccountDecisionRequestDTO;
import com.stackminds.odc_connect.dto.AdminAccountRequestDTO;
import com.stackminds.odc_connect.dto.AdminRequestDTO;
import com.stackminds.odc_connect.dto.AdminResponseDTO;
import com.stackminds.odc_connect.dto.UserResponseDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.AdminMapper;
import com.stackminds.odc_connect.mapper.UserMapper;
import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.model.AdminModel;
import com.stackminds.odc_connect.model.ParticipantModel;
import com.stackminds.odc_connect.model.RecruiterModel;
import com.stackminds.odc_connect.model.UserModel;
import com.stackminds.odc_connect.repository.AdminRepository;
import com.stackminds.odc_connect.repository.RecruiterRepository;
import com.stackminds.odc_connect.repository.UserRepository;
import java.time.LocalDateTime;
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
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RecruiterRepository recruiterRepository;
    private final VivierService vivierService;

    @Transactional
    public AdminResponseDTO createAdmin(AdminRequestDTO requestDTO) {
        userService.checkEmailAvailable(requestDTO.getEmail());
        userService.checkPhoneAvailable(requestDTO.getPhone());
        AdminModel admin = adminMapper.toEntity(requestDTO);
        admin.setPassword_hash(passwordEncoder.encode(requestDTO.getPassword()));
        return adminMapper.toResponseDTO(adminRepository.save(admin));
    }

    public PageResponseDTO<AdminResponseDTO> getAllAdmins(Pageable pageable) {
        return PageResponseDTO.from(adminRepository.findAll(Paging.sorted(pageable, Sort.by("id")))
                .map(adminMapper::toResponseDTO));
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

    /** L'administrateur modifie ses propres informations, sans toucher à son mot de passe. */
    @Transactional
    public AdminResponseDTO updateOwnAccount(Long id, AdminAccountRequestDTO request) {
        AdminModel admin = getAdminEntityById(id);
        // Sans tenir compte de la casse : la connexion par e-mail ne la distingue pas.
        if (!admin.getEmail().equalsIgnoreCase(request.email())
                && userRepository.existsByEmailIgnoreCaseAndClosedAtIsNull(request.email())) {
            throw new DuplicateResourceException("Un utilisateur avec cet email existe déjà : " + request.email());
        }
        if (!admin.getPhone().equals(request.phone())) {
            userService.checkPhoneAvailable(request.phone());
        }
        admin.setFirst_name(request.firstName());
        admin.setLast_name(request.lastName());
        admin.setEmail(request.email());
        admin.setPhone(request.phone());
        return adminMapper.toResponseDTO(admin);
    }

    /** Révoque ou rétablit l'accès d'un utilisateur et trace la décision. */
    @Transactional
    public UserResponseDTO decideAccount(Long adminId, Long userId, AccountDecisionRequestDTO requestDTO) {
        AdminModel admin = getAdminEntityById(adminId);
        UserModel user = userService.getUserEntityById(userId);
        // ODC ne valide ni ne refuse les inscriptions : un compte est actif dès sa création.
        if (requestDTO.getStatus() != AccountStatusEnum.APPROVED
                && requestDTO.getStatus() != AccountStatusEnum.SUSPENDED) {
            throw new IllegalArgumentException("Un accès peut seulement être révoqué ou rétabli");
        }
        if (user.getId().equals(admin.getId())) {
            throw new IllegalArgumentException("Vous ne pouvez pas changer le statut de votre propre compte");
        }
        if (requestDTO.getStatus() == AccountStatusEnum.APPROVED && user.getClosedAt() != null) {
            reopen(user);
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

    /** Rétablit un compte résilié, sauf si un autre compte a repris son numéro, son e-mail ou son nom. */
    private void reopen(UserModel user) {
        userService.checkPhoneAvailable(user.getPhone());
        userService.checkEmailAvailable(user.getEmail());
        Object account = Hibernate.unproxy(user);
        if (account instanceof RecruiterModel recruiter) {
            if (recruiterRepository.findByCompanyName(recruiter.getCompany_name()).isPresent()) {
                throw new DuplicateResourceException("Une entreprise porte déjà ce nom : " + recruiter.getCompany_name());
            }
            recruiter.setIs_closed(false);
        }
        user.setClosedAt(null);
        // Un nouveau compte, lui aussi résilié depuis, peut encore tenir son entrée du vivier.
        if (account instanceof ParticipantModel participant && participant.getVivier() == null) {
            vivierService.relink(participant);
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
