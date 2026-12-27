package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.SkillRequestDTO;
import com.stackminds.odc_connect.dto.SkillResponseDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.SkillMapper;
import com.stackminds.odc_connect.model.SkillModel;
import com.stackminds.odc_connect.repository.ParticipantSkillRepository;
import com.stackminds.odc_connect.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Logique métier du référentiel des compétences.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SkillService {

	private final SkillRepository skillRepository;
	private final ParticipantSkillRepository participantSkillRepository;
	private final SkillMapper skillMapper;

	@Transactional
	public SkillResponseDTO createSkill(SkillRequestDTO requestDTO) {
		checkNameAvailable(requestDTO.getName());
		SkillModel skill = skillMapper.toEntity(requestDTO);
		return skillMapper.toResponseDTO(skillRepository.save(skill));
	}

	public List<SkillResponseDTO> getAllSkills() {
		return skillRepository.findAllByOrderByNameAsc()
				.stream()
				.map(skillMapper::toResponseDTO)
				.toList();
	}

	public SkillResponseDTO getSkillById(Long id) {
		return skillMapper.toResponseDTO(getSkillEntityById(id));
	}

	public SkillModel getSkillEntityById(Long id) {
		return skillRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Compétence introuvable avec id=" + id));
	}

	@Transactional
	public SkillResponseDTO updateSkill(Long id, SkillRequestDTO requestDTO) {
		SkillModel skill = getSkillEntityById(id);
		if (!skill.getName().equalsIgnoreCase(requestDTO.getName().strip())) {
			checkNameAvailable(requestDTO.getName());
		}
		skillMapper.updateEntity(requestDTO, skill);
		return skillMapper.toResponseDTO(skillRepository.save(skill));
	}

	@Transactional
	public void deleteSkill(Long id) {
		SkillModel skill = getSkillEntityById(id);
		if (participantSkillRepository.existsBySkillId(id)) {
			throw new IllegalArgumentException(
					"La compétence « " + skill.getName() + " » est utilisée par des participants : suppression impossible");
		}
		skillRepository.delete(skill);
	}

	private void checkNameAvailable(String name) {
		if (skillRepository.existsByNameIgnoreCase(name.strip())) {
			throw new DuplicateResourceException("Une compétence avec ce nom existe déjà : " + name.strip());
		}
	}
}
