package com.stackminds.odc_connect.service;

import java.time.Instant;
import java.util.List;

import com.stackminds.odc_connect.config.JwtConfig;
import com.stackminds.odc_connect.config.JwtProperties;
import com.stackminds.odc_connect.dto.LoginRequestDTO;
import com.stackminds.odc_connect.dto.LoginResponseDTO;
import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.model.AdminModel;
import com.stackminds.odc_connect.model.PhoneNumbers;
import com.stackminds.odc_connect.model.RecruiterModel;
import com.stackminds.odc_connect.model.UserModel;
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
	private final PasswordEncoder passwordEncoder;
	private final JwtEncoder jwtEncoder;
	private final JwtProperties jwtProperties;

	public LoginResponseDTO login(LoginRequestDTO request) {
		String identifier = request.identifier().trim();
		UserModel user = userRepository.findByEmailIgnoreCase(identifier)
				.or(() -> userRepository.findByPhone(PhoneNumbers.normalize(identifier)))
				.filter(found -> passwordEncoder.matches(request.password(), found.getPassword_hash()))
				.orElseThrow(() -> new BadCredentialsException("Identifiant ou mot de passe incorrect"));
		// Le statut n'est révélé qu'à qui connaît le mot de passe.
		if (user.getStatus() != AccountStatusEnum.APPROVED) {
			throw new DisabledException(statusMessage(user.getStatus()));
		}
		String role = roleOf(user);
		return new LoginResponseDTO(token(user, role), jwtProperties.ttl().toSeconds(), user.getEmail(), role);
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
