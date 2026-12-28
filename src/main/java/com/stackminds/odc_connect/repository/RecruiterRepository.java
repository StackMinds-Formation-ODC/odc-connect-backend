package com.stackminds.odc_connect.repository;

import java.util.Optional;

import com.stackminds.odc_connect.model.RecruiterModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RecruiterRepository extends JpaRepository<RecruiterModel, Long> {

    @Query("select r from RecruiterModel r where lower(r.company_name) = lower(:name)")
    Optional<RecruiterModel> findByCompanyName(@Param("name") String name);
}
