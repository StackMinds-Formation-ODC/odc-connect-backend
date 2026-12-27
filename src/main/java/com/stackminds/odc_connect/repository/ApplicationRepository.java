package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.ApplicationModel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<ApplicationModel, Long> {

    List<ApplicationModel> findByParticipantId(Long participantId);

    List<ApplicationModel> findByOfferId(Long offerId);

    boolean existsByParticipantIdAndOfferId(Long participantId, Long offerId);
}
