package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.RoleModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<RoleModel, Long> {

    boolean existsByName(String name);
}
