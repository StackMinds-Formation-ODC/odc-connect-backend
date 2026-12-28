package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.OwnProfileRequestDTO;
import com.stackminds.odc_connect.dto.ParticipantResponseDTO;
import com.stackminds.odc_connect.mapper.ParticipantMapper;
import com.stackminds.odc_connect.model.InterestEnum;
import com.stackminds.odc_connect.model.ParticipantModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Modification du profil par le participant connecté. */
@Service
@RequiredArgsConstructor
@Transactional
public class OwnProfileService {

	private final ParticipantService participantService;
	private final ParticipantMapper participantMapper;
	private final UserService userService;
	private final FileStorageService files;
	private final ProfileCompletionService completion;

	public ParticipantResponseDTO update(Long participantId, OwnProfileRequestDTO request) {
		ParticipantModel participant = participantService.getActiveParticipant(participantId);
		if (!participant.getEmail().equalsIgnoreCase(request.email())) {
			userService.checkEmailAvailable(request.email());
		}
		participant.setEmail(request.email());
		participant.setFirst_name(request.firstName());
		participant.setLast_name(request.lastName());
		participant.setBio(request.bio());
		participant.setJob(request.job());
		participant.setCity(request.city());
		participant.setCenter_of_interest(InterestEnum.join(request.centerOfInterest()));
		participant.setWhatsapp_phone(request.whatsappPhone());
		participant.setGithub_url(request.githubUrl());
		participant.setLinkedin_url(request.linkedinUrl());
		completion.refresh(participant);
		return participantMapper.toResponseDTO(participant);
	}

	public ParticipantResponseDTO replaceFile(Long participantId, FileKind kind, byte[] content) {
		ParticipantModel participant = participantService.getActiveParticipant(participantId);
		files.deleteAfterCommit(nameOf(participant, kind));
		assign(participant, kind, files.store(kind, content));
		completion.refresh(participant);
		return participantMapper.toResponseDTO(participant);
	}

	public ParticipantResponseDTO removeFile(Long participantId, FileKind kind) {
		ParticipantModel participant = participantService.getActiveParticipant(participantId);
		files.deleteAfterCommit(nameOf(participant, kind));
		assign(participant, kind, null);
		completion.refresh(participant);
		return participantMapper.toResponseDTO(participant);
	}

	@Transactional(readOnly = true)
	public FileStorageService.StoredFile readFile(Long participantId, FileKind kind) {
		return files.load(nameOf(participantService.getActiveParticipant(participantId), kind));
	}

	private static String nameOf(ParticipantModel participant, FileKind kind) {
		return kind == FileKind.PHOTO ? participant.getPhoto_url() : participant.getCv_pdf_url();
	}

	private static void assign(ParticipantModel participant, FileKind kind, String name) {
		if (kind == FileKind.PHOTO) {
			participant.setPhoto_url(name);
		} else {
			participant.setCv_pdf_url(name);
		}
	}
}
