package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.SkillModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SkillRepository extends JpaRepository<SkillModel, Long> {

    boolean existsByName(String name);
}
