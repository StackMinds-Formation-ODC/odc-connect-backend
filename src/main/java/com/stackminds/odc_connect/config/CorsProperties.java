package com.stackminds.odc_connect.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("odc.cors")
public record CorsProperties(List<String> allowedOrigins) {
}
