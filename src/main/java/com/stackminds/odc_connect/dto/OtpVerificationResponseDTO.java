package com.stackminds.odc_connect.dto;

/** Preuve de vérification du numéro, à présenter pour créer le compte. */
public record OtpVerificationResponseDTO(String verificationToken) {
}
