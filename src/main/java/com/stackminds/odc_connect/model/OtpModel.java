package com.stackminds.odc_connect.model;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Code OTP d'inscription d'un numéro, puis preuve de sa vérification. Seuls des hachés sont stockés. */
@Entity
@Table(name = "codes_otp")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OtpModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "telephone", nullable = false, unique = true, length = 20)
	private String phone;

	/** Null dès que le code a servi ou a été annulé. */
	@Column(name = "code_hache")
	private String codeHash;

	@Column(name = "date_envoi", nullable = false)
	private Instant sentAt;

	@Column(name = "date_expiration", nullable = false)
	private Instant expiresAt;

	@Column(name = "tentatives", nullable = false)
	private int attempts;

	@Column(name = "date_blocage")
	private Instant lockedUntil;

	@Column(name = "jeton_hache")
	private String tokenHash;

	@Column(name = "jeton_expiration")
	private Instant tokenExpiresAt;

	public OtpModel(String phone) {
		this.phone = phone;
	}

	public boolean isLocked(Instant now) {
		return lockedUntil != null && now.isBefore(lockedUntil);
	}
}
