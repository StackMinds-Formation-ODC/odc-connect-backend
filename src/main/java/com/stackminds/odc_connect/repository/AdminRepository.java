package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.AdminModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<AdminModel, Long> {
}
