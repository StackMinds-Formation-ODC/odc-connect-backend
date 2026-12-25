package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.OfferModel;
import com.stackminds.odc_connect.model.OfferStatusEnum;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OfferRepository extends JpaRepository<OfferModel, Long> {

    List<OfferModel> findByStatus(OfferStatusEnum status);

    List<OfferModel> findByRecruiterId(Long recruiterId);
}
