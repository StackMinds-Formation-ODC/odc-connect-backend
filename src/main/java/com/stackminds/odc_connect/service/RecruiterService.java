package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.RecruiterRequestDTO;
import com.stackminds.odc_connect.dto.RecruiterResponseDTO;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.RecruiterMapper;
import com.stackminds.odc_connect.model.RecruiterModel;
import com.stackminds.odc_connect.repository.RecruiterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Logique métier des recruteurs.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecruiterService {

    private final RecruiterRepository recruiterRepository;
    private final RecruiterMapper recruiterMapper;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public RecruiterResponseDTO createRecruiter(RecruiterRequestDTO requestDTO) {
        userService.checkEmailAvailable(requestDTO.getEmail());
        userService.checkPhoneAvailable(requestDTO.getPhone());

        RecruiterModel recruiter = recruiterMapper.toEntity(requestDTO);
        recruiter.setPassword_hash(passwordEncoder.encode(requestDTO.getPassword()));
        return recruiterMapper.toResponseDTO(recruiterRepository.save(recruiter));
    }

    public List<RecruiterResponseDTO> getAllRecruiters() {
        return recruiterRepository.findAll()
                .stream()
                .map(recruiterMapper::toResponseDTO)
                .toList();
    }

    public RecruiterResponseDTO getRecruiterById(Long id) {
        return recruiterMapper.toResponseDTO(getRecruiterEntityById(id));
    }

    public RecruiterModel getRecruiterEntityById(Long id) {
        return recruiterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Recruteur introuvable avec id=" + id));
    }

    @Transactional
    public RecruiterResponseDTO updateRecruiter(Long id, RecruiterRequestDTO requestDTO) {
        RecruiterModel recruiter = getRecruiterEntityById(id);
        if (!recruiter.getEmail().equals(requestDTO.getEmail())) {
            userService.checkEmailAvailable(requestDTO.getEmail());
        }
        if (!recruiter.getPhone().equals(requestDTO.getPhone())) {
            userService.checkPhoneAvailable(requestDTO.getPhone());
        }
        recruiterMapper.updateEntity(requestDTO, recruiter);
        recruiter.setPassword_hash(passwordEncoder.encode(requestDTO.getPassword()));
        return recruiterMapper.toResponseDTO(recruiterRepository.save(recruiter));
    }

    @Transactional
    public void deleteRecruiter(Long id) {
        recruiterRepository.delete(getRecruiterEntityById(id));
    }
}
