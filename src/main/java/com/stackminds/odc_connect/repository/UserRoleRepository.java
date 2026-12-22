package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.UserRoleModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRoleModel, Long> {

    List<UserRoleModel> findByUserId(Long userId);

    boolean existsByUserIdAndRoleId(Long userId, Long roleId);
}
