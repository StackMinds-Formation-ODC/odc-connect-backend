package com.stackminds.odc_connect.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import com.stackminds.odc_connect.model.RolePermissionModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolePermissionRepository extends JpaRepository<RolePermissionModel, Long> {

    Page<RolePermissionModel> findByRoleId(Long roleId, Pageable pageable);

    boolean existsByRoleIdAndPermissionId(Long roleId, Long permissionId);
}
