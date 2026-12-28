package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.OtpModel;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface OtpRepository extends JpaRepository<OtpModel, Long> {

	/** Verrouille la ligne : des essais simultanés ne doivent pas contourner le compteur de tentatives. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<OtpModel> findByPhone(String phone);
}
