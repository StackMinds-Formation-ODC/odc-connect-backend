package com.stackminds.odc_connect.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

	/** Horloge injectée pour tester les expirations sans attendre. */
	@Bean
	Clock clock() {
		return Clock.systemUTC();
	}
}
