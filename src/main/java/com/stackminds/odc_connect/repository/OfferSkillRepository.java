package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.OfferSkillModel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OfferSkillRepository extends JpaRepository<OfferSkillModel, Long> {

    List<OfferSkillModel> findByOfferId(Long offerId);

    boolean existsByOfferIdAndSkillId(Long offerId, Long skillId);
}
