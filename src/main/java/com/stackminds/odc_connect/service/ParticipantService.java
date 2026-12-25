package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.ParticipantRequestDTO;
import com.stackminds.odc_connect.dto.ParticipantResponseDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.ParticipantMapper;
import com.stackminds.odc_connect.model.ParticipantModel;
import com.stackminds.odc_connect.repository.ParticipantRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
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
        if (!participant.getPhone().equals(requestDTO.getPhone())) {
            userService.checkPhoneAvailable(requestDTO.getPhone());
        }
        if (!participant.getMatricule_odc().equals(requestDTO.getMatriculeOdc())
                && participantRepository.matriculeExists(requestDTO.getMatriculeOdc())) {
            throw new DuplicateResourceException("Ce matricule ODC existe déjà : " + requestDTO.getMatriculeOdc());
        }
        participantMapper.updateEntity(requestDTO, participant);
        participant.setPassword_hash(passwordEncoder.encode(requestDTO.getPassword()));
        participant.calculateCompletionScore();
        return participantMapper.toResponseDTO(participantRepository.save(participant));
    }

    public ParticipantResponseDTO getParticipantById(Long id) {
        return participantMapper.toResponseDTO(getParticipantEntityById(id));
    }

    public ParticipantModel getParticipantEntityById(Long id) {
        return participantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Participant introuvable avec id=" + id));
    }
}
