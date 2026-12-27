package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.ProfileItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface ProfileItemRepository<T extends ProfileItem> extends JpaRepository<T, Long> {

	List<T> findByParticipantId(Long participantId);

	boolean existsByParticipantId(Long participantId);

	/** La recherche par propriétaire empêche d'atteindre l'élément d'un autre participant. */
	Optional<T> findByIdAndParticipantId(Long id, Long participantId);
}
