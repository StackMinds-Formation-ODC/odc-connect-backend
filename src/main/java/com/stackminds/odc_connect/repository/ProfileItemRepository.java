package com.stackminds.odc_connect.repository;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import com.stackminds.odc_connect.model.ProfileItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface ProfileItemRepository<T extends ProfileItem> extends JpaRepository<T, Long> {

	List<T> findByParticipantId(Long participantId);

	/** En requête écrite, le tri accepte les noms de champs à soulignés (start_date). */
	@Query("select i from #{#entityName} i where i.participant.id = :participantId")
	Page<T> findPageByParticipantId(@Param("participantId") Long participantId, Pageable pageable);

	boolean existsByParticipantId(Long participantId);

	/** La recherche par propriétaire empêche d'atteindre l'élément d'un autre participant. */
	Optional<T> findByIdAndParticipantId(Long id, Long participantId);
}
