package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.OwnSkillRequestDTO;
import com.stackminds.odc_connect.dto.OwnSkillResponseDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.model.ParticipantModel;
import com.stackminds.odc_connect.model.ParticipantSkillModel;
import com.stackminds.odc_connect.model.SkillModel;
import com.stackminds.odc_connect.repository.ParticipantSkillRepository;
import com.stackminds.odc_connect.repository.SkillRepository;
import java.util.Objects;
import org.springframework.stereotype.Service;

/** Compétences du participant connecté ; une compétence absente du catalogue y est ajoutée. */
@Service
public class OwnSkillService
		extends ProfileItemService<ParticipantSkillModel, OwnSkillRequestDTO, OwnSkillResponseDTO> {

	private static final int MAX_SKILLS = 15;

	private final SkillRepository skillRepository;

	public OwnSkillService(ParticipantSkillRepository repository, ParticipantService participantService,
			SkillRepository skillRepository, ProfileCompletionService completion) {
		super(repository, participantService, completion);
		this.skillRepository = skillRepository;
	}

	@Override
	protected ParticipantSkillModel newItem() {
		return new ParticipantSkillModel();
	}

	@Override
	protected void apply(OwnSkillRequestDTO request, ParticipantSkillModel item) {
		SkillModel skill = findOrCreate(request.name().strip());
		checkAllowed(item, skill);
		item.setSkill(skill);
		item.setLevel(request.level());
		item.setYears_experience(Objects.requireNonNullElse(request.yearsExperience(), 0));
	}

	@Override
	protected OwnSkillResponseDTO toResponse(ParticipantSkillModel item) {
		return new OwnSkillResponseDTO(item.getId(), item.getSkill().getName(), item.getLevel(),
				item.getYears_experience());
	}

	@Override
	protected void afterCreate(ParticipantSkillModel item) {
		item.getParticipant().getParticipant_skills().add(item);
	}

	@Override
	protected void beforeDelete(ParticipantSkillModel item) {
		item.getParticipant().getParticipant_skills().remove(item);
	}

	private SkillModel findOrCreate(String name) {
		return skillRepository.findFirstByNameIgnoreCase(name)
				.orElseGet(() -> skillRepository.save(new SkillModel(null, name, null)));
	}

	private static void checkAllowed(ParticipantSkillModel item, SkillModel skill) {
		ParticipantModel participant = item.getParticipant();
		boolean duplicate = participant.getParticipant_skills().stream()
				.anyMatch(other -> other != item && other.getSkill().getId().equals(skill.getId()));
		if (duplicate) {
			throw new DuplicateResourceException("Cette compétence est déjà sur le profil");
		}
		if (item.getId() == null && participant.getParticipant_skills().size() >= MAX_SKILLS) {
			throw new IllegalArgumentException("Un profil ne peut pas dépasser " + MAX_SKILLS + " compétences");
		}
	}
}
