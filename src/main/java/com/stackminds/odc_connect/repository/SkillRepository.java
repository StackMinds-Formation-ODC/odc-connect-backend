package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.SkillModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SkillRepository extends JpaRepository<SkillModel, Long> {

	boolean existsByNameIgnoreCase(String name);

	List<SkillModel> findAllByOrderByNameAsc();
}
