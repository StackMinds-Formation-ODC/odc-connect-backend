package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.ParticipantResponseDTO;
import com.stackminds.odc_connect.dto.RegistrationRequestDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Inscription publique d'un participant, réservée aux numéros vérifiés. */
@Service
@RequiredArgsConstructor
public class RegistrationService {

	private final OtpService otpService;
	private final ParticipantService participantService;

	@Transactional
	public ParticipantResponseDTO register(RegistrationRequestDTO request) {
		otpService.consume(request.participant().getPhone(), request.verificationToken());
		return participantService.createParticipant(request.participant());
	}
}
