package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.ParticipantSkillModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipantSkillRepository extends JpaRepository<ParticipantSkillModel, Long> {

	/** Vrai si au moins un participant déclare cette compétence. */
	boolean existsBySkillId(Long skillId);
}
