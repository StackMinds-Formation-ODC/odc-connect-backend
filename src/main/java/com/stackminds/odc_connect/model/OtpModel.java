package com.stackminds.odc_connect.model;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Code OTP d'inscription d'un numéro, puis preuve de sa vérification. Seuls des hachés sont stockés. */
@Entity
@Table(name = "otp_codes")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OtpModel {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "phone", nullable = false, unique = true, length = 20)
	private String phone;

	/** Null dès que le code a servi ou a été annulé. */
	@Column(name = "code_hash")
	private String codeHash;

	@Column(name = "sent_at", nullable = false)
	private Instant sentAt;

	@Column(name = "expires_at", nullable = false)
	private Instant expiresAt;

	@Column(name = "attempts", nullable = false)
	private int attempts;

	@Column(name = "locked_until")
	private Instant lockedUntil;

	@Column(name = "token_hash")
	private String tokenHash;

	@Column(name = "token_expires_at")
	private Instant tokenExpiresAt;

	public OtpModel(String phone) {
		this.phone = phone;
	}

	public boolean isLocked(Instant now) {
		return lockedUntil != null && now.isBefore(lockedUntil);
	}
}
