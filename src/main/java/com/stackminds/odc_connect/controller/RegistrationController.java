package com.stackminds.odc_connect.controller;

import com.stackminds.odc_connect.dto.OtpRequestDTO;
import com.stackminds.odc_connect.dto.OtpSentResponseDTO;
import com.stackminds.odc_connect.dto.OtpVerificationRequestDTO;
import com.stackminds.odc_connect.dto.OtpVerificationResponseDTO;
import com.stackminds.odc_connect.dto.ParticipantResponseDTO;
import com.stackminds.odc_connect.dto.RegistrationRequestDTO;
import com.stackminds.odc_connect.service.OtpService;
import com.stackminds.odc_connect.service.RegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/registrations")
@RequiredArgsConstructor
public class RegistrationController {

	private final OtpService otpService;
	private final RegistrationService registrationService;

	@PostMapping("/otp")
	public OtpSentResponseDTO sendCode(@Valid @RequestBody OtpRequestDTO request) {
		return otpService.send(request.phone());
	}

	@PostMapping("/otp/verification")
	public OtpVerificationResponseDTO verifyCode(@Valid @RequestBody OtpVerificationRequestDTO request) {
		return new OtpVerificationResponseDTO(otpService.verify(request.phone(), request.code()));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ParticipantResponseDTO register(@Valid @RequestBody RegistrationRequestDTO request) {
		return registrationService.register(request);
	}
}
