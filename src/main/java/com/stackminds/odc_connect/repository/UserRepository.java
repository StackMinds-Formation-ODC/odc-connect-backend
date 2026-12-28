package com.stackminds.odc_connect.repository;

import java.util.Optional;
import com.stackminds.odc_connect.model.UserModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserModel, Long> {

    boolean existsByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhone(String phone);

    Optional<UserModel> findByEmailIgnoreCase(String email);

    Optional<UserModel> findByPhone(String phone);
}
