package com.stackminds.odc_connect.controller;

import com.stackminds.odc_connect.dto.LoginRequestDTO;
import com.stackminds.odc_connect.dto.LoginResponseDTO;
import com.stackminds.odc_connect.dto.PasswordChangeRequestDTO;
import com.stackminds.odc_connect.security.CurrentUser;
import com.stackminds.odc_connect.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;
	private final CurrentUser currentUser;

	@PostMapping("/login")
	public LoginResponseDTO login(@Valid @RequestBody LoginRequestDTO request) {
		return authService.login(request);
	}

	@PostMapping("/password")
	public LoginResponseDTO changePassword(@Valid @RequestBody PasswordChangeRequestDTO request) {
		return authService.changePassword(currentUser.id(), request);
	}
}
