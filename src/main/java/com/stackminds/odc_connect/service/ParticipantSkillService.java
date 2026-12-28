package com.stackminds.odc_connect.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.ParticipantSkillRequestDTO;
import com.stackminds.odc_connect.dto.ParticipantSkillResponseDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.ParticipantSkillMapper;
import com.stackminds.odc_connect.model.ParticipantModel;
import com.stackminds.odc_connect.model.ParticipantSkillModel;
import com.stackminds.odc_connect.model.SkillModel;
import com.stackminds.odc_connect.repository.ParticipantSkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ParticipantSkillService {

    private final ParticipantSkillRepository participantSkillRepository;
    private final ParticipantSkillMapper participantSkillMapper;
    private final ParticipantService participantService;
    private final SkillService skillService;
    private final ProfileCompletionService completion;

    private static final int MAX_SKILLS = 15;

    @Transactional
    public ParticipantSkillResponseDTO addSkill(ParticipantSkillRequestDTO requestDTO) {
        ParticipantModel participant = participantService.getParticipantEntityById(requestDTO.getParticipantId());
        SkillModel skill = skillService.getSkillEntityById(requestDTO.getSkillId());
        if (participantSkillRepository.existsByParticipantIdAndSkillId(participant.getId(), skill.getId())) {
            throw new DuplicateResourceException("Cette compétence est déjà sur le profil");
        }
        if (participant.getParticipant_skills().size() >= MAX_SKILLS) {
            throw new IllegalArgumentException("Un profil ne peut pas dépasser " + MAX_SKILLS + " compétences");
        }
        ParticipantSkillModel saved = participantSkillRepository.save(
                participantSkillMapper.toEntity(requestDTO, participant, skill));
        participant.getParticipant_skills().add(saved);
        completion.refresh(participant);
        return participantSkillMapper.toResponseDTO(saved);
    }

    public PageResponseDTO<ParticipantSkillResponseDTO> getSkillsByParticipant(Long participantId, Pageable pageable) {
        participantService.getParticipantEntityById(participantId);
        return PageResponseDTO.from(participantSkillRepository.findPageByParticipantId(participantId, Paging.sorted(pageable, Sort.by("id")))
                .map(participantSkillMapper::toResponseDTO));
    }

    /** Le participant et la compétence du corps de requête sont ignorés : on ne change que niveau et expérience. */
    @Transactional
    public ParticipantSkillResponseDTO updateParticipantSkill(Long id, ParticipantSkillRequestDTO requestDTO) {
        ParticipantSkillModel participantSkill = getParticipantSkillEntityById(id);
        participantSkillMapper.updateEntity(requestDTO, participantSkill);
        return participantSkillMapper.toResponseDTO(participantSkill);
    }

    @Transactional
    public void removeSkill(Long id) {
        ParticipantSkillModel participantSkill = getParticipantSkillEntityById(id);
        ParticipantModel participant = participantSkill.getParticipant();
        if (participant.getParticipant_skills().size() <= 1) {
            throw new IllegalArgumentException("Un profil doit garder au moins une compétence");
        }
        participant.getParticipant_skills().remove(participantSkill);
        participantSkillRepository.delete(participantSkill);
        completion.refresh(participant);
    }

    public ParticipantSkillResponseDTO getParticipantSkillById(Long id) {
        return participantSkillMapper.toResponseDTO(getParticipantSkillEntityById(id));
    }

    public ParticipantSkillModel getParticipantSkillEntityById(Long id) {
        return participantSkillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compétence du participant introuvable avec id=" + id));
    }
}
