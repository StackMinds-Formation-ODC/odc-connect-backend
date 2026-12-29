package com.stackminds.odc_connect.repository;

import java.util.List;
import java.util.Optional;
import com.stackminds.odc_connect.model.UserModel;
import org.springframework.data.jpa.repository.JpaRepository;

/** Les comptes résiliés restent en base : seul un compte non résilié occupe un numéro ou un e-mail. */
public interface UserRepository extends JpaRepository<UserModel, Long> {

    boolean existsByEmail(String email);

    boolean existsByEmailAndClosedAtIsNull(String email);

    boolean existsByEmailIgnoreCaseAndClosedAtIsNull(String email);

    boolean existsByPhoneAndClosedAtIsNull(String phone);

    Optional<UserModel> findByEmailIgnoreCaseAndClosedAtIsNull(String email);

    Optional<UserModel> findByPhoneAndClosedAtIsNull(String phone);

    List<UserModel> findByEmailIgnoreCaseAndClosedAtIsNotNull(String email);

    List<UserModel> findByPhoneAndClosedAtIsNotNull(String phone);
}
