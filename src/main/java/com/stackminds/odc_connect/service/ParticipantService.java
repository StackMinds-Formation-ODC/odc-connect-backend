package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.ParticipantProfileRequestDTO;
import com.stackminds.odc_connect.dto.ParticipantRequestDTO;
import com.stackminds.odc_connect.dto.ParticipantResponseDTO;
import com.stackminds.odc_connect.dto.ParticipantSkillRequestDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.ParticipantMapper;
import com.stackminds.odc_connect.model.ParticipantModel;
import com.stackminds.odc_connect.model.ParticipantSkillModel;
import com.stackminds.odc_connect.model.SkillModel;
import com.stackminds.odc_connect.repository.ParticipantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Logique métier des participants : inscription, profil et compétences.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ParticipantService {

	/** Nombre maximal de compétences déclarées par un participant (cahier des charges). */
	static final int MAX_SKILLS = 15;

	private final ParticipantRepository participantRepository;
	private final ParticipantMapper participantMapper;
	private final UserService userService;
	private final SkillService skillService;
	private final PasswordEncoder passwordEncoder;

	@Transactional
	public ParticipantResponseDTO createParticipant(ParticipantRequestDTO requestDTO) {
		userService.checkEmailAvailable(requestDTO.getEmail());
		userService.checkPhoneAvailable(requestDTO.getPhone());
		if (participantRepository.existsByMatriculeOdc(requestDTO.getMatriculeOdc().strip())) {
			throw new DuplicateResourceException(
					"Un participant avec ce matricule ODC existe déjà : " + requestDTO.getMatriculeOdc());
		}

		ParticipantModel participant = participantMapper.toEntity(requestDTO);
		participant.setPassword_hash(passwordEncoder.encode(requestDTO.getPassword()));
		return participantMapper.toResponseDTO(participantRepository.save(participant));
	}

	public List<ParticipantResponseDTO> getAllParticipants() {
		return participantRepository.findAllByOrderByLastNameAscFirstNameAsc()
				.stream()
				.map(participantMapper::toResponseDTO)
				.toList();
	}

	public ParticipantResponseDTO getParticipantById(Long id) {
		return participantMapper.toResponseDTO(getParticipantEntityById(id));
	}

	public ParticipantModel getParticipantEntityById(Long id) {
		return participantRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Participant introuvable avec id=" + id));
	}

	@Transactional
	public ParticipantResponseDTO updateProfile(Long id, ParticipantProfileRequestDTO requestDTO) {
		ParticipantModel participant = getParticipantEntityById(id);
		participantMapper.updateProfile(requestDTO, participant);
		return participantMapper.toResponseDTO(participant);
	}

	@Transactional
	public void deleteParticipant(Long id) {
		participantRepository.delete(getParticipantEntityById(id));
	}

	/**
	 * Ajoute la compétence au profil, ou met à jour son niveau si elle y est déjà.
	 * Refuse une 16e compétence.
	 */
	@Transactional
	public ParticipantResponseDTO saveSkill(Long participantId, Long skillId, ParticipantSkillRequestDTO requestDTO) {
		ParticipantModel participant = getParticipantEntityById(participantId);
		SkillModel skill = skillService.getSkillEntityById(skillId);

		Optional<ParticipantSkillModel> existing = findParticipantSkill(participant, skillId);
		if (existing.isPresent()) {
			existing.get().changeProficiency(requestDTO.getLevel(), requestDTO.getYearsExperience());
		} else {
			if (participant.getParticipantSkills().size() >= MAX_SKILLS) {
				throw new IllegalArgumentException(
						"Un participant ne peut pas déclarer plus de " + MAX_SKILLS + " compétences");
			}
			participant.addSkill(skill, requestDTO.getLevel(), requestDTO.getYearsExperience());
		}
		return participantMapper.toResponseDTO(participantRepository.saveAndFlush(participant));
	}

	@Transactional
	public ParticipantResponseDTO removeSkill(Long participantId, Long skillId) {
		ParticipantModel participant = getParticipantEntityById(participantId);
		ParticipantSkillModel participantSkill = findParticipantSkill(participant, skillId)
				.orElseThrow(() -> new ResourceNotFoundException(
						"Le participant id=" + participantId + " n'a pas la compétence id=" + skillId));
		participant.removeSkill(participantSkill.getSkill());
		return participantMapper.toResponseDTO(participant);
	}

	private Optional<ParticipantSkillModel> findParticipantSkill(ParticipantModel participant, Long skillId) {
		return participant.getParticipantSkills().stream()
				.filter(ps -> ps.getSkill().getId().equals(skillId))
				.findFirst();
	}
}
