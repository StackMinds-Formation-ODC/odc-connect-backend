package com.stackminds.odc_connect.config;

import java.time.Duration;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Signature des jetons (HS256 : secret d'au moins 32 caractères). */
@Validated
@ConfigurationProperties("odc.jwt")
public record JwtProperties(@NotNull @Size(min = 32) String secret, @NotNull Duration ttl) {
}
