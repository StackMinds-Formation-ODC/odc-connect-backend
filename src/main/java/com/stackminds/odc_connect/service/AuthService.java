package com.stackminds.odc_connect.service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import com.stackminds.odc_connect.config.JwtConfig;
import com.stackminds.odc_connect.config.JwtProperties;
import com.stackminds.odc_connect.dto.AccountClosureRequestDTO;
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

	/** Motif de la décision, affiché à l'administrateur. */
	private static final String CLOSURE_COMMENT = "Compte résilié par son titulaire";

	private final UserRepository userRepository;
	private final RecruiterRepository recruiterRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtEncoder jwtEncoder;
	private final JwtProperties jwtProperties;

	public LoginResponseDTO login(LoginRequestDTO request) {
		String identifier = request.identifier().trim();
		// Un numéro réinscrit après résiliation mène au nouveau compte, pas à l'ancien.
		UserModel user = activeAccount(identifier)
				.filter(found -> passwordMatches(request, found))
				.or(() -> closedAccounts(identifier).filter(found -> passwordMatches(request, found)).findFirst())
				.orElseThrow(() -> new BadCredentialsException("Identifiant ou mot de passe incorrect"));
		// Le statut n'est révélé qu'à qui connaît le mot de passe.
		if (user.getClosedAt() != null) {
			throw new DisabledException(roleOf(user).equals(Roles.PARTICIPANT)
					? "Ce compte a été résilié. Vous pouvez vous réinscrire avec le même numéro."
					: "Ce compte a été résilié. Contactez ODC pour en ouvrir un nouveau.");
		}
		if (user.getStatus() != AccountStatusEnum.APPROVED) {
			throw new DisabledException(statusMessage(user.getStatus()));
		}
		return session(user);
	}

	private Optional<UserModel> activeAccount(String identifier) {
		return userRepository.findByEmailIgnoreCaseAndClosedAtIsNull(identifier)
				.or(() -> userRepository.findByPhoneAndClosedAtIsNull(PhoneNumbers.normalize(identifier)))
				// Les entreprises se connectent aussi avec leur nom.
				.or(() -> recruiterRepository.findByCompanyName(identifier).map(UserModel.class::cast));
	}

	private Stream<UserModel> closedAccounts(String identifier) {
		return Stream.of(
				userRepository.findByEmailIgnoreCaseAndClosedAtIsNotNull(identifier),
				userRepository.findByPhoneAndClosedAtIsNotNull(PhoneNumbers.normalize(identifier)),
				recruiterRepository.findClosedByCompanyName(identifier))
				.flatMap(List::stream);
	}

	private boolean passwordMatches(LoginRequestDTO request, UserModel user) {
		return passwordEncoder.matches(request.password(), user.getPassword_hash());
	}

	/**
	 * Résiliation par le titulaire : un accès révoqué, rien n'est supprimé. Son numéro et son e-mail peuvent
	 * resservir à un nouveau compte ; sinon un administrateur peut rétablir celui-ci.
	 */
	@Transactional
	public void closeAccount(Long userId, AccountClosureRequestDTO request) {
		UserModel user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec id=" + userId));
		if (user.getStatus() != AccountStatusEnum.APPROVED) {
			throw new DisabledException(statusMessage(user.getStatus()));
		}
		// 400 et non 401 : la session reste ouverte, seule la saisie est à corriger.
		if (!passwordEncoder.matches(request.password(), user.getPassword_hash())) {
			throw new IllegalArgumentException("Le mot de passe est incorrect");
		}
		user.setStatus(AccountStatusEnum.SUSPENDED);
		user.setValidated_by(null);
		user.setValidated_at(LocalDateTime.now());
		user.setValidation_comment(CLOSURE_COMMENT);
		user.setClosedAt(LocalDateTime.now());
		if (Hibernate.unproxy(user) instanceof RecruiterModel recruiter) {
			recruiter.setIs_approved(false);
			recruiter.setIs_closed(true);
		}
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
