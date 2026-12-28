package com.stackminds.odc_connect.service;

import java.time.Instant;
import java.util.List;

import com.stackminds.odc_connect.config.JwtConfig;
import com.stackminds.odc_connect.config.JwtProperties;
import com.stackminds.odc_connect.dto.LoginRequestDTO;
import com.stackminds.odc_connect.dto.LoginResponseDTO;
import com.stackminds.odc_connect.dto.PasswordChangeRequestDTO;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.model.AdminModel;
import com.stackminds.odc_connect.model.PhoneNumbers;
import com.stackminds.odc_connect.model.RecruiterModel;
import com.stackminds.odc_connect.model.UserModel;
import com.stackminds.odc_connect.repository.RecruiterRepository;
import com.stackminds.odc_connect.repository.UserRepository;
import com.stackminds.odc_connect.security.Roles;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Vérifie les identifiants et délivre le jeton d'accès. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

	private final UserRepository userRepository;
	private final RecruiterRepository recruiterRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtEncoder jwtEncoder;
	private final JwtProperties jwtProperties;

	public LoginResponseDTO login(LoginRequestDTO request) {
		String identifier = request.identifier().trim();
		UserModel user = userRepository.findByEmailIgnoreCase(identifier)
				.or(() -> userRepository.findByPhone(PhoneNumbers.normalize(identifier)))
				// Les entreprises se connectent aussi avec leur nom.
				.or(() -> recruiterRepository.findByCompanyName(identifier).map(UserModel.class::cast))
				.filter(found -> passwordEncoder.matches(request.password(), found.getPassword_hash()))
				.orElseThrow(() -> new BadCredentialsException("Identifiant ou mot de passe incorrect"));
		// Le statut n'est révélé qu'à qui connaît le mot de passe.
		if (user.getStatus() != AccountStatusEnum.APPROVED) {
			throw new DisabledException(statusMessage(user.getStatus()));
		}
		return session(user);
	}

	/** Change le mot de passe et délivre un jeton avec le vrai rôle du compte. */
	@Transactional
	public LoginResponseDTO changePassword(Long userId, PasswordChangeRequestDTO request) {
		UserModel user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec id=" + userId));
		if (user.getStatus() != AccountStatusEnum.APPROVED) {
			throw new DisabledException(statusMessage(user.getStatus()));
		}
		// 400 et non 401 : la session reste ouverte, seule la saisie est à corriger.
		if (!passwordEncoder.matches(request.currentPassword(), user.getPassword_hash())) {
			throw new IllegalArgumentException("Le mot de passe actuel est incorrect");
		}
		if (request.newPassword().equals(request.currentPassword())
				|| request.newPassword().equals(RecruiterService.DEFAULT_PASSWORD)) {
			throw new IllegalArgumentException("Choisissez un mot de passe différent du mot de passe par défaut");
		}
		user.setPassword_hash(passwordEncoder.encode(request.newPassword()));
		user.setMust_change_password(false);
		return session(user);
	}

	private LoginResponseDTO session(UserModel user) {
		String role = roleOf(user);
		boolean mustChange = user.getMust_change_password();
		String granted = mustChange ? Roles.PASSWORD_CHANGE : role;
		return new LoginResponseDTO(token(user, granted), jwtProperties.ttl().toSeconds(), user.getEmail(), role,
				mustChange);
	}

	private String token(UserModel user, String role) {
		Instant now = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(JwtConfig.ISSUER)
				.subject(String.valueOf(user.getId()))
				.issuedAt(now)
				.expiresAt(now.plus(jwtProperties.ttl()))
				.claim("roles", List.of(role))
				.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}

	private static String roleOf(UserModel user) {
		Object account = Hibernate.unproxy(user);
		if (account instanceof AdminModel) {
			return Roles.ADMIN;
		}
		return account instanceof RecruiterModel ? Roles.RECRUITER : Roles.PARTICIPANT;
	}

	private static String statusMessage(AccountStatusEnum status) {
		return switch (status) {
			case PENDING -> "Votre compte est en attente de validation par ODC.";
			case REJECTED -> "Votre compte a été refusé par l'administration ODC.";
			default -> "Votre compte est suspendu. Veuillez contacter ODC.";
		};
	}
}
