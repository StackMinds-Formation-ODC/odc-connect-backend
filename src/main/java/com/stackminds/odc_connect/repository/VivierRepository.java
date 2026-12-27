package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.VivierModel;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VivierRepository extends JpaRepository<VivierModel, Long> {

    Optional<VivierModel> findByPhone(String phone);
}
