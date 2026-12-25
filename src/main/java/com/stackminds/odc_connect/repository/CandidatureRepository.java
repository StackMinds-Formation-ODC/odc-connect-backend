package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.CandidatureModel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CandidatureRepository extends JpaRepository<CandidatureModel, Long> {

    List<CandidatureModel> findByParticipantId(Long participantId);

    List<CandidatureModel> findByOfferId(Long offerId);

    boolean existsByParticipantIdAndOfferId(Long participantId, Long offerId);
}
