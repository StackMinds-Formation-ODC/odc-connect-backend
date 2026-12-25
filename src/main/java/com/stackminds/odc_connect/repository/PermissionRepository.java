package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.PermissionModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionRepository extends JpaRepository<PermissionModel, Long> {

    boolean existsByCode(String code);
}
