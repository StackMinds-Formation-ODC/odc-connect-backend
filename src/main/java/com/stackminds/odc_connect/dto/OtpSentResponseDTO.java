package com.stackminds.odc_connect.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * @param phone numéro normalisé auquel le code a été envoyé
 * @param demoCode renseigné uniquement si `odc.otp.expose-code` est actif (développement)
 */
public record OtpSentResponseDTO(
		String phone,
		long expiresInSeconds,
		@JsonInclude(JsonInclude.Include.NON_NULL) String demoCode) {
}
