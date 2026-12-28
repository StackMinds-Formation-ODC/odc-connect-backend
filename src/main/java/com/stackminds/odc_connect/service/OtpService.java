package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.config.OtpProperties;
import com.stackminds.odc_connect.dto.OtpSentResponseDTO;
import com.stackminds.odc_connect.exception.InvalidOtpException;
import com.stackminds.odc_connect.exception.OtpThrottledException;
import com.stackminds.odc_connect.exception.PhoneNotVerifiedException;
import com.stackminds.odc_connect.model.OtpModel;
import com.stackminds.odc_connect.model.PhoneNumbers;
import com.stackminds.odc_connect.repository.OtpRepository;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Prouve qu'un numéro du vivier appartient bien à la personne qui s'inscrit. */
@Service
@RequiredArgsConstructor
public class OtpService {

	static final Duration CODE_TTL = Duration.ofMinutes(10);
	static final Duration TOKEN_TTL = Duration.ofMinutes(30);
	static final Duration RESEND_DELAY = Duration.ofSeconds(60);
	static final Duration LOCK_DURATION = Duration.ofMinutes(15);
	static final int MAX_ATTEMPTS = 3;

	private static final SecureRandom RANDOM = new SecureRandom();

	private final OtpRepository otpRepository;
	private final VivierService vivierService;
	private final UserService userService;
	private final SmsSender smsSender;
	private final PasswordEncoder passwordEncoder;
	private final OtpProperties properties;
	private final Clock clock;

	/** Envoie un nouveau code, seulement à un numéro du vivier qui n'a pas encore de compte. */
	@Transactional
	public OtpSentResponseDTO send(String rawPhone) {
		String phone = PhoneNumbers.normalize(rawPhone);
		vivierService.check(phone);
		userService.checkPhoneAvailable(phone);
		Instant now = clock.instant();
		OtpModel otp = otpRepository.findByPhone(phone).orElseGet(() -> new OtpModel(phone));
		checkCanSend(otp, now);
		// Les essais ratés survivent au renvoi d'un code encore valide, sinon le blocage serait contournable.
		if (otp.getLockedUntil() != null || otp.getExpiresAt() != null && !now.isBefore(otp.getExpiresAt())) {
			otp.setAttempts(0);
			otp.setLockedUntil(null);
		}
		String code = "%06d".formatted(RANDOM.nextInt(1_000_000));
		otp.setCodeHash(passwordEncoder.encode(code));
		otp.setSentAt(now);
		otp.setExpiresAt(now.plus(CODE_TTL));
		otp.setTokenHash(null);
		otp.setTokenExpiresAt(null);
		otpRepository.save(otp);
		// Un échec d'envoi annule la transaction : le délai de renvoi n'est pas consommé.
		smsSender.send(phone, "ODC Connect : votre code est %s. Il expire dans %d minutes."
				.formatted(code, CODE_TTL.toMinutes()));
		return new OtpSentResponseDTO(phone, CODE_TTL.toSeconds(), properties.exposeCode() ? code : null);
	}

	/** Vérifie le code et renvoie la preuve à présenter pour créer le compte. */
	// Les refus sont des exceptions, mais le compteur de tentatives doit quand même être enregistré.
	@Transactional(noRollbackFor = {InvalidOtpException.class, OtpThrottledException.class})
	public String verify(String rawPhone, String code) {
		Instant now = clock.instant();
		OtpModel otp = otpRepository.findByPhone(PhoneNumbers.normalize(rawPhone))
				.orElseThrow(() -> new InvalidOtpException("Aucun code en cours pour ce numéro. Demandez un code."));
		checkNotLocked(otp, now);
		if (otp.getCodeHash() == null || !now.isBefore(otp.getExpiresAt())) {
			throw new InvalidOtpException("Ce code a expiré. Demandez un nouveau code.");
		}
		if (!passwordEncoder.matches(code, otp.getCodeHash())) {
			reject(otp, now);
		}
		byte[] bytes = new byte[32];
		RANDOM.nextBytes(bytes);
		String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
		otp.setCodeHash(null);
		otp.setAttempts(0);
		otp.setLockedUntil(null);
		otp.setTokenHash(passwordEncoder.encode(token));
		otp.setTokenExpiresAt(now.plus(TOKEN_TTL));
		return token;
	}

	/** Consomme la preuve : elle ne sert qu'une fois, et reste disponible si la création du compte échoue. */
	@Transactional
	public void consume(String phone, String token) {
		OtpModel otp = otpRepository.findByPhone(phone)
				.filter(found -> found.getTokenHash() != null && clock.instant().isBefore(found.getTokenExpiresAt()))
				.filter(found -> passwordEncoder.matches(token, found.getTokenHash()))
				.orElseThrow(() -> new PhoneNotVerifiedException(
						"La vérification du numéro n'est plus valable. Recommencez l'inscription."));
		otpRepository.delete(otp);
	}

	private void reject(OtpModel otp, Instant now) {
		otp.setAttempts(otp.getAttempts() + 1);
		if (otp.getAttempts() >= MAX_ATTEMPTS) {
			otp.setCodeHash(null);
			otp.setLockedUntil(now.plus(LOCK_DURATION));
			checkNotLocked(otp, now);
		}
		throw new InvalidOtpException("Code incorrect. Tentative %d/%d.".formatted(otp.getAttempts(), MAX_ATTEMPTS));
	}

	private void checkCanSend(OtpModel otp, Instant now) {
		checkNotLocked(otp, now);
		if (otp.getSentAt() != null && now.isBefore(otp.getSentAt().plus(RESEND_DELAY))) {
			throw new OtpThrottledException("Un code vient d'être envoyé. Patientez une minute avant un nouvel envoi.");
		}
	}

	private void checkNotLocked(OtpModel otp, Instant now) {
		if (otp.isLocked(now)) {
			long minutes = Duration.between(now, otp.getLockedUntil()).plusSeconds(59).toMinutes();
			throw new OtpThrottledException(
					"Trop de tentatives incorrectes. Réessayez dans %d minute(s).".formatted(minutes));
		}
	}
}
