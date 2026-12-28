package com.stackminds.odc_connect.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Compte IKODDI, lu seulement si {@code odc.sms.provider=ikoddi}.
 *
 * @param apiKey clé d'API, fournie par variable d'environnement
 * @param groupId identifiant de l'organisation chez IKODDI
 * @param sender nom d'expéditeur affiché sur le téléphone ; « Ikoddi » est accepté sans demande préalable
 */
@Validated
@ConfigurationProperties("odc.sms.ikoddi")
public record IkoddiProperties(
		@NotBlank String apiKey,
		@NotBlank String groupId,
		@DefaultValue("Ikoddi") @NotBlank @Size(max = 11) String sender,
		@DefaultValue("https://api.ikoddi.com/api/v1") @NotBlank String baseUrl) {
}
