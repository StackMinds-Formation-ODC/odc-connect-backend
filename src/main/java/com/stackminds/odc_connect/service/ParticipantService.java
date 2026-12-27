package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.dto.ParticipantRequestDTO;
import com.stackminds.odc_connect.dto.ParticipantResponseDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.ParticipantMapper;
import com.stackminds.odc_connect.model.ParticipantModel;
import com.stackminds.odc_connect.repository.ParticipantRepository;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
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

    @Transactional
    public ParticipantResponseDTO createParticipant(ParticipantRequestDTO requestDTO) {
        userService.checkEmailAvailable(requestDTO.getEmail());
        userService.checkPhoneAvailable(requestDTO.getPhone());
        if (participantRepository.matriculeExists(requestDTO.getMatriculeOdc())) {
            throw new DuplicateResourceException("Ce matricule ODC existe déjà : " + requestDTO.getMatriculeOdc());
        }
        ParticipantModel participant = participantMapper.toEntity(requestDTO);
        participant.setPassword_hash(passwordEncoder.encode(requestDTO.getPassword()));
        participant.calculateCompletionScore();
        vivierService.link(participant);
        // Numéro du vivier vérifié par OTP : le participant se connecte sans validation ODC.
        participant.setStatus(AccountStatusEnum.APPROVED);
        return participantMapper.toResponseDTO(participantRepository.save(participant));
    }

    public List<ParticipantResponseDTO> getAllParticipants() {
        return participantRepository.findAll().stream().map(participantMapper::toResponseDTO).toList();
    }

    @Transactional
    public void deleteParticipant(Long id) {
        participantRepository.delete(getParticipantEntityById(id));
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
        if (!Objects.equals(participant.getMatricule_odc(), requestDTO.getMatriculeOdc())
                && participantRepository.matriculeExists(requestDTO.getMatriculeOdc())) {
            throw new DuplicateResourceException("Ce matricule ODC existe déjà : " + requestDTO.getMatriculeOdc());
        }
        participantMapper.updateEntity(requestDTO, participant);
        if (phoneChanged) {
            vivierService.link(participant);
        }
        participant.setPassword_hash(passwordEncoder.encode(requestDTO.getPassword()));
        participant.calculateCompletionScore();
        return participantMapper.toResponseDTO(participantRepository.save(participant));
    }

    public ParticipantResponseDTO getParticipantById(Long id) {
        return participantMapper.toResponseDTO(getParticipantEntityById(id));
    }

    /** Profil de l'utilisateur connecté ; un jeton encore valide ne suffit pas si le compte a été suspendu. */
    public ParticipantResponseDTO getOwnProfile(Long id) {
        ParticipantModel participant = getParticipantEntityById(id);
        if (participant.getStatus() != AccountStatusEnum.APPROVED) {
            throw new DisabledException("Votre compte n'est plus actif. Veuillez contacter ODC.");
        }
        return participantMapper.toResponseDTO(participant);
    }

    public ParticipantModel getParticipantEntityById(Long id) {
        return participantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Participant introuvable avec id=" + id));
    }
}
