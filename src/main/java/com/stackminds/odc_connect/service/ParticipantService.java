package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.ParticipantRequestDTO;
import com.stackminds.odc_connect.dto.ParticipantResponseDTO;
import com.stackminds.odc_connect.dto.ParticipantStatsResponseDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.ParticipantMapper;
import com.stackminds.odc_connect.model.ParticipantModel;
import com.stackminds.odc_connect.repository.ParticipantRepository;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ParticipantService {

    private final ParticipantRepository participantRepository;
    private final ParticipantMapper participantMapper;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final VivierService vivierService;
    private final FileStorageService fileStorage;
    private final ProfileCompletionService completion;

    @Transactional
    public ParticipantResponseDTO createParticipant(ParticipantRequestDTO requestDTO) {
        userService.checkEmailAvailable(requestDTO.getEmail());
        userService.checkPhoneAvailable(requestDTO.getPhone());
        if (participantRepository.odcRegistrationNumberExists(requestDTO.getOdcRegistrationNumber())) {
            throw new DuplicateResourceException("Ce matricule ODC existe déjà : " + requestDTO.getOdcRegistrationNumber());
        }
        ParticipantModel participant = participantMapper.toEntity(requestDTO);
        participant.setPassword_hash(passwordEncoder.encode(requestDTO.getPassword()));
        vivierService.link(participant);
        // Numéro du vivier vérifié par OTP : le participant se connecte sans validation ODC.
        participant.setStatus(AccountStatusEnum.APPROVED);
        ParticipantModel saved = participantRepository.save(participant);
        completion.refresh(saved);
        return participantMapper.toResponseDTO(saved);
    }

    /** Le tri est imposé (ordre d'inscription) : celui demandé par le client est ignoré. */
    public PageResponseDTO<ParticipantResponseDTO> getParticipants(String search, Pageable pageable) {
        Pageable bounded = Paging.sorted(pageable, Sort.by("id"));
        return PageResponseDTO.from(participantRepository.search(search.strip(), bounded)
                .map(participantMapper::toResponseDTO));
    }

    /** Un accès qui n'est pas actif est un accès révoqué : il n'y a pas d'attente de validation. */
    public ParticipantStatsResponseDTO getStats() {
        long total = participantRepository.count();
        long active = participantRepository.countByStatus(AccountStatusEnum.APPROVED);
        return new ParticipantStatsResponseDTO(total, active, total - active);
    }

    @Transactional
    public void deleteParticipant(Long id) {
        ParticipantModel participant = getParticipantEntityById(id);
        participantRepository.delete(participant);
        fileStorage.deleteAfterCommit(participant.getPhoto_url());
        fileStorage.deleteAfterCommit(participant.getCv_pdf_url());
    }

    @Transactional
    public ParticipantResponseDTO updateParticipant(Long id, ParticipantRequestDTO requestDTO) {
        ParticipantModel participant = getParticipantEntityById(id);
        if (!participant.getEmail().equals(requestDTO.getEmail())) {
            userService.checkEmailAvailable(requestDTO.getEmail());
        }
        boolean phoneChanged = !participant.getPhone().equals(requestDTO.getPhone());
        if (phoneChanged) {
            userService.checkPhoneAvailable(requestDTO.getPhone());
        }
        if (!Objects.equals(participant.getOdc_registration_number(), requestDTO.getOdcRegistrationNumber())
                && participantRepository.odcRegistrationNumberExists(requestDTO.getOdcRegistrationNumber())) {
            throw new DuplicateResourceException("Ce matricule ODC existe déjà : " + requestDTO.getOdcRegistrationNumber());
        }
        participantMapper.updateEntity(requestDTO, participant);
        if (phoneChanged) {
            vivierService.link(participant);
        }
        participant.setPassword_hash(passwordEncoder.encode(requestDTO.getPassword()));
        completion.refresh(participant);
        return participantMapper.toResponseDTO(participantRepository.save(participant));
    }

    public ParticipantResponseDTO getParticipantById(Long id) {
        return participantMapper.toResponseDTO(getParticipantEntityById(id));
    }

    public ParticipantResponseDTO getOwnProfile(Long id) {
        return participantMapper.toResponseDTO(getActiveParticipant(id));
    }

    /** Participant connecté ; un jeton encore valide ne suffit pas si le compte a été suspendu. */
    public ParticipantModel getActiveParticipant(Long id) {
        ParticipantModel participant = getParticipantEntityById(id);
        if (participant.getStatus() != AccountStatusEnum.APPROVED) {
            throw new DisabledException("Votre compte n'est plus actif. Veuillez contacter ODC.");
        }
        return participant;
    }

    public ParticipantModel getParticipantEntityById(Long id) {
        return participantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Participant introuvable avec id=" + id));
    }
}
