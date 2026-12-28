package com.stackminds.odc_connect.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.RecruiterRequestDTO;
import com.stackminds.odc_connect.dto.RecruiterResponseDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.RecruiterMapper;
import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.model.RecruiterModel;
import com.stackminds.odc_connect.repository.RecruiterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.DisabledException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Logique métier des recruteurs.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecruiterService {

    /** Remis à chaque nouvelle entreprise, à changer à la première connexion. */
    public static final String DEFAULT_PASSWORD = "password123";

    private final RecruiterRepository recruiterRepository;
    private final RecruiterMapper recruiterMapper;
    private final UserService userService;
    private final AdminService adminService;
    private final PasswordEncoder passwordEncoder;

    /** Compte créé par un administrateur : validé d'emblée, avec le mot de passe par défaut. */
    @Transactional
    public RecruiterResponseDTO createRecruiter(Long adminId, RecruiterRequestDTO requestDTO) {
        requestDTO.setCompanyName(requestDTO.getCompanyName().strip());
        checkCompanyNameAvailable(requestDTO.getCompanyName());
        requestDTO.setEmail(StringUtils.hasText(requestDTO.getEmail())
                ? requestDTO.getEmail().strip()
                : defaultEmail(requestDTO.getCompanyName()));
        userService.checkEmailAvailable(requestDTO.getEmail());
        userService.checkPhoneAvailable(requestDTO.getPhone());

        RecruiterModel recruiter = recruiterMapper.toEntity(requestDTO);
        recruiter.setPassword_hash(passwordEncoder.encode(DEFAULT_PASSWORD));
        recruiter.setMust_change_password(true);
        recruiter.setStatus(AccountStatusEnum.APPROVED);
        recruiter.setIs_approved(true);
        recruiter.setValidated_by(adminService.getAdminEntityById(adminId));
        recruiter.setValidated_at(LocalDateTime.now());
        return recruiterMapper.toResponseDTO(recruiterRepository.save(recruiter));
    }

    private void checkCompanyNameAvailable(String name) {
        if (recruiterRepository.findByCompanyName(name).isPresent()) {
            throw new DuplicateResourceException("Une entreprise porte déjà ce nom : " + name);
        }
    }

    private static String defaultEmail(String companyName) {
        String local = Normalizer.normalize(companyName, Normalizer.Form.NFD)
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");
        if (local.isEmpty()) {
            throw new IllegalArgumentException("Saisissez une adresse e-mail pour cette entreprise");
        }
        return local + "@gmail.com";
    }

    public PageResponseDTO<RecruiterResponseDTO> getAllRecruiters(Pageable pageable) {
        return PageResponseDTO.from(recruiterRepository.findAll(Paging.sorted(pageable, Sort.by("id")))
                .map(recruiterMapper::toResponseDTO));
    }

    public RecruiterResponseDTO getRecruiterById(Long id) {
        return recruiterMapper.toResponseDTO(getRecruiterEntityById(id));
    }

    /** Entreprise connectée ; un jeton encore valide ne suffit pas si le compte a été suspendu. */
    public RecruiterModel getActiveRecruiter(Long id) {
        RecruiterModel recruiter = getRecruiterEntityById(id);
        if (recruiter.getStatus() != AccountStatusEnum.APPROVED) {
            throw new DisabledException("Votre compte n'est plus actif. Veuillez contacter ODC.");
        }
        return recruiter;
    }

    public RecruiterModel getRecruiterEntityById(Long id) {
        return recruiterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Recruteur introuvable avec id=" + id));
    }

    @Transactional
    public RecruiterResponseDTO updateRecruiter(Long id, RecruiterRequestDTO requestDTO) {
        RecruiterModel recruiter = getRecruiterEntityById(id);
        requestDTO.setCompanyName(requestDTO.getCompanyName().strip());
        if (!recruiter.getCompany_name().equalsIgnoreCase(requestDTO.getCompanyName())) {
            checkCompanyNameAvailable(requestDTO.getCompanyName());
        }
        if (!StringUtils.hasText(requestDTO.getEmail())) {
            requestDTO.setEmail(recruiter.getEmail());
        }
        if (!recruiter.getEmail().equals(requestDTO.getEmail())) {
            userService.checkEmailAvailable(requestDTO.getEmail());
        }
        if (!recruiter.getPhone().equals(requestDTO.getPhone())) {
            userService.checkPhoneAvailable(requestDTO.getPhone());
        }
        recruiterMapper.updateEntity(requestDTO, recruiter);
        return recruiterMapper.toResponseDTO(recruiterRepository.save(recruiter));
    }

    @Transactional
    public void deleteRecruiter(Long id) {
        recruiterRepository.delete(getRecruiterEntityById(id));
    }
}
