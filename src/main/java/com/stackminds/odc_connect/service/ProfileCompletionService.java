package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.model.ParticipantModel;
import com.stackminds.odc_connect.repository.ExperienceRepository;
import com.stackminds.odc_connect.repository.FormationRepository;
import com.stackminds.odc_connect.repository.LangageSpokeRepository;
import com.stackminds.odc_connect.repository.ParticipantSkillRepository;
import com.stackminds.odc_connect.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Met à jour le score de complétion ; à appeler après toute modification du profil. */
@Service
@RequiredArgsConstructor
public class ProfileCompletionService {

	private final ParticipantSkillRepository skills;
	private final ExperienceRepository experiences;
	private final FormationRepository formations;
	private final ProjectRepository projects;
	private final LangageSpokeRepository spokenLanguages;

	public void refresh(ParticipantModel participant) {
		Long id = participant.getId();
		participant.calculateCompletionScore(
				skills.existsByParticipantId(id),
				experiences.existsByParticipantId(id),
				formations.existsByParticipantId(id),
				projects.existsByParticipantId(id),
				spokenLanguages.existsByParticipantId(id));
	}
}
