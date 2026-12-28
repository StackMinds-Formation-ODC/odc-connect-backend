package com.stackminds.odc_connect.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** @param exposeCode renvoie le code dans la réponse : développement uniquement. */
@ConfigurationProperties("odc.otp")
public record OtpProperties(boolean exposeCode) {
}
