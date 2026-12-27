package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.ParticipantModel;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ParticipantRepository extends JpaRepository<ParticipantModel, Long> {

	boolean existsByMatriculeOdc(String matriculeOdc);

	/** Liste triée par nom, compétences chargées en une seule requête (évite le N+1). */
	@EntityGraph(attributePaths = {"participantSkills", "participantSkills.skill"})
	List<ParticipantModel> findAllByOrderByLastNameAscFirstNameAsc();
}
