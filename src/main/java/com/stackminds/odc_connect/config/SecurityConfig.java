package com.stackminds.odc_connect.config;

import java.time.Duration;
import java.util.List;

import com.stackminds.odc_connect.security.Roles;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableConfigurationProperties({CorsProperties.class, OtpProperties.class, FileProperties.class})
public class SecurityConfig {

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.csrf(AbstractHttpConfigurer::disable)
			.cors(Customizer.withDefaults())
			.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(auth -> auth
				// Sondes Docker / orchestrateur : sans authentification
				.requestMatchers("/actuator/health/**", "/actuator/info").permitAll()
				// Connexion : par nature sans jeton. Les comptes entreprise sont créés par un administrateur.
				.requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
				// Seule route ouverte au compte dont le mot de passe par défaut est à changer
				.requestMatchers(HttpMethod.POST, "/api/auth/password").authenticated()
				// Espace entreprise : l'identifiant vient du jeton
				.requestMatchers("/api/recruiters/me", "/api/recruiters/me/**").hasRole(Roles.RECRUITER)
				// Offres validées par un administrateur
				.requestMatchers(HttpMethod.GET, "/api/offers/published", "/api/offers/published/**")
						.hasRole(Roles.PARTICIPANT)
				// Inscription d'un participant : le numéro est prouvé par OTP avant toute création
				.requestMatchers(HttpMethod.POST, "/api/registrations", "/api/registrations/otp",
						"/api/registrations/otp/verification").permitAll()
				.requestMatchers(HttpMethod.GET, "/api/skills/**").authenticated()
				// Son propre profil uniquement : l'identifiant vient du jeton
				.requestMatchers("/api/participants/me", "/api/participants/me/**").hasRole(Roles.PARTICIPANT)
				// Tout le reste est réservé aux administrateurs tant que les règles de propriété n'existent pas
				.anyRequest().hasRole(Roles.ADMIN))
			.oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(rolesConverter())));
		return http.build();
	}

	@Bean
	CorsConfigurationSource corsConfigurationSource(CorsProperties properties) {
		CorsConfiguration cors = new CorsConfiguration();
		cors.setAllowedOrigins(properties.allowedOrigins());
		cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
		cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
		cors.setMaxAge(Duration.ofHours(1));
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/api/**", cors);
		return source;
	}

	private static JwtAuthenticationConverter rolesConverter() {
		JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
		authorities.setAuthoritiesClaimName("roles");
		authorities.setAuthorityPrefix("ROLE_");
		JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
		converter.setJwtGrantedAuthoritiesConverter(authorities);
		return converter;
	}
}
