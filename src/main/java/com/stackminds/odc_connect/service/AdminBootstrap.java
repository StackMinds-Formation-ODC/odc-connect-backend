package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.config.AdminBootstrapProperties;
import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.model.AdminModel;
import com.stackminds.odc_connect.model.PhoneNumbers;
import com.stackminds.odc_connect.repository.AdminRepository;
import com.stackminds.odc_connect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Crée le premier administrateur quand la base n'en a aucun. Il n'est jamais recréé ensuite, même si son e-mail a
 * changé : le compte au mot de passe de départ ne doit pas réapparaître.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@EnableConfigurationProperties(AdminBootstrapProperties.class)
public class AdminBootstrap implements ApplicationRunner {

	private final AdminBootstrapProperties properties;
	private final AdminRepository adminRepository;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Override
	public void run(ApplicationArguments args) {
		if (!StringUtils.hasText(properties.email()) || !StringUtils.hasText(properties.password())
				|| adminRepository.count() > 0 || userRepository.existsByEmail(properties.email())) {
			return;
		}
		AdminModel admin = new AdminModel();
		admin.setEmail(properties.email());
		admin.setPhone(PhoneNumbers.normalize(properties.phone()));
		admin.setPassword_hash(passwordEncoder.encode(properties.password()));
		admin.setStatus(AccountStatusEnum.APPROVED);
		adminRepository.save(admin);
		log.info("Administrateur initial créé");
	}
}
