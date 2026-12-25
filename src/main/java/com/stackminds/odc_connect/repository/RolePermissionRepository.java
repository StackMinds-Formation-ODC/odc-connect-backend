package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.RolePermissionModel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolePermissionRepository extends JpaRepository<RolePermissionModel, Long> {

    List<RolePermissionModel> findByRoleId(Long roleId);

    boolean existsByRoleIdAndPermissionId(Long roleId, Long permissionId);
}
