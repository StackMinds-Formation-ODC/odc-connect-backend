package com.stackminds.odc_connect.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import com.stackminds.odc_connect.model.UserRoleModel;
import org.springframework.data.jpa.repository.JpaRepository;


public interface UserRoleRepository extends JpaRepository<UserRoleModel, Long> {

    Page<UserRoleModel> findByUserId(Long userId, Pageable pageable);

    boolean existsByUserIdAndRoleId(Long userId, Long roleId);
}
