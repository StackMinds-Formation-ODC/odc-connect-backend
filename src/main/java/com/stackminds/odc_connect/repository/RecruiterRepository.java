package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.RecruiterModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecruiterRepository extends JpaRepository<RecruiterModel, Long> {
}
