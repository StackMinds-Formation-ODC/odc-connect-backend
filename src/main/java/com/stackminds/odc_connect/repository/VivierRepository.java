package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.VivierModel;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VivierRepository extends JpaRepository<VivierModel, Long> {

    Optional<VivierModel> findByPhone(String phone);

    @Query("select v.phone from VivierModel v where v.phone in :phones")
    Set<String> findExistingPhones(@Param("phones") Collection<String> phones);
}
