package com.stackminds.odc_connect.dto;

public record LoginResponseDTO(String accessToken, long expiresIn, String email, String role,
		boolean mustChangePassword) {
}
