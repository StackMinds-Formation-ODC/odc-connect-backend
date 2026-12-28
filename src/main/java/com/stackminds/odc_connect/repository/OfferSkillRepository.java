package com.stackminds.odc_connect.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import com.stackminds.odc_connect.model.OfferSkillModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OfferSkillRepository extends JpaRepository<OfferSkillModel, Long> {

    Page<OfferSkillModel> findByOfferId(Long offerId, Pageable pageable);

    boolean existsByOfferIdAndSkillId(Long offerId, Long skillId);
}
