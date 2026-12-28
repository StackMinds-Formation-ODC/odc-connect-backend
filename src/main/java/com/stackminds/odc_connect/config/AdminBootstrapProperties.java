package com.stackminds.odc_connect.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Premier administrateur ; rien n'est créé si l'e-mail ou le mot de passe est vide. */
@ConfigurationProperties("odc.admin")
public record AdminBootstrapProperties(String email, String password, String phone) {
}
