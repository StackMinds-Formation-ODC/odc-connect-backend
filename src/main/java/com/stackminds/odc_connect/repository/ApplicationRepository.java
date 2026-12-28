package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.model.ApplicationModel;
import com.stackminds.odc_connect.model.ApplicationStatusEnum;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ApplicationRepository extends JpaRepository<ApplicationModel, Long> {

    Page<ApplicationModel> findByParticipantId(Long participantId, Pageable pageable);

    Optional<ApplicationModel> findByIdAndParticipantId(Long id, Long participantId);

    Page<ApplicationModel> findByOfferId(Long offerId, Pageable pageable);

    long countByParticipantId(Long participantId);

    long countByParticipantIdAndStatus(Long participantId, ApplicationStatusEnum status);

    // Le profil d'un compte suspendu n'est plus communiqué : le filtre est dans la requête pour que les pages soient pleines.
    Page<ApplicationModel> findByOfferRecruiterIdAndParticipantStatusAndStatusIn(Long recruiterId,
            AccountStatusEnum accountStatus, Collection<ApplicationStatusEnum> statuses, Pageable pageable);

    // Parmi ces offres, celles auxquelles le participant a postulé.
    List<ApplicationModel> findByParticipantIdAndOfferIdIn(Long participantId, Collection<Long> offerIds);

    boolean existsByParticipantIdAndOfferId(Long participantId, Long offerId);

    // Recherche par candidat, offre ou entreprise ; une recherche vide garde tout.
    @EntityGraph(attributePaths = {"participant", "offer", "offer.recruiter"})
    @Query("""
            select a from ApplicationModel a
            where a.status in :statuses
              and (locate(lower(:term), lower(concat(a.participant.first_name, ' ', a.participant.last_name))) > 0
                or locate(lower(:term), lower(a.offer.title)) > 0
                or locate(lower(:term), lower(a.offer.recruiter.company_name)) > 0)
            """)
    Page<ApplicationModel> search(@Param("term") String term,
            @Param("statuses") Collection<ApplicationStatusEnum> statuses, Pageable pageable);
}
