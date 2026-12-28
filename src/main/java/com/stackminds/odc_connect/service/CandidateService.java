package com.stackminds.odc_connect.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.ApplicationStatusRequestDTO;
import com.stackminds.odc_connect.dto.CandidateProfileDTO;
import com.stackminds.odc_connect.dto.CandidateSummaryDTO;
import com.stackminds.odc_connect.dto.InterviewRequestDTO;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.CandidateMapper;
import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.model.ApplicationModel;
import com.stackminds.odc_connect.model.ApplicationStatusEnum;
import com.stackminds.odc_connect.model.ParticipantModel;
import com.stackminds.odc_connect.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;

/**
 * Candidatures reçues par l'entreprise connectée. Elle n'atteint le profil d'un participant qu'à travers une
 * candidature à l'une de ses offres.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CandidateService {

	private final ApplicationRepository repository;
	private final ApplicationService applicationService;
	private final RecruiterService recruiterService;
	private final CandidateMapper mapper;
	private final FileStorageService files;
	private final OwnSkillService skills;
	private final ExperienceService experiences;
	private final FormationService formations;
	private final ProjectService projects;
	private final LangageSpokeService languages;

	/** {@code status} absent : tous les statuts. */
	public PageResponseDTO<CandidateSummaryDTO> list(Long recruiterId, ApplicationStatusEnum status,
			Pageable pageable) {
		recruiterService.getActiveRecruiter(recruiterId);
		var statuses = status == null ? EnumSet.allOf(ApplicationStatusEnum.class) : EnumSet.of(status);
		return PageResponseDTO.from(repository
				.findByOfferRecruiterIdAndParticipantStatusAndStatusIn(recruiterId, AccountStatusEnum.APPROVED,
						statuses, Paging.sorted(pageable, Sort.by(Sort.Direction.DESC, "id")))
				.map(mapper::toSummary));
	}

	/** Ouvrir un profil marque la candidature comme vue. */
	@Transactional
	public CandidateProfileDTO open(Long recruiterId, Long applicationId) {
		ApplicationModel application = own(recruiterId, applicationId);
		if (application.getStatus() == ApplicationStatusEnum.SENT) {
			application.changeStatus(ApplicationStatusEnum.VIEWED);
		}
		Long participantId = application.getParticipant().getId();
		return mapper.toProfile(application, new CandidateProfileDTO.Background(
				skills.list(participantId), experiences.list(participantId), formations.list(participantId),
				projects.list(participantId), languages.list(participantId)));
	}

	@Transactional
	public CandidateSummaryDTO changeStatus(Long recruiterId, Long applicationId,
			ApplicationStatusRequestDTO request) {
		ApplicationModel application = own(recruiterId, applicationId);
		applicationService.changeStatus(applicationId, request);
		return mapper.toSummary(application);
	}

	@Transactional
	public CandidateSummaryDTO scheduleInterview(Long recruiterId, Long applicationId, InterviewRequestDTO request) {
		ApplicationModel application = own(recruiterId, applicationId);
		String message = request.message() == null || request.message().isBlank()
				? null : request.message().strip();
		application.scheduleInterview(request.at(), request.location().strip(), message);
		return mapper.toSummary(application);
	}

	@Transactional
	public CandidateSummaryDTO cancelInterview(Long recruiterId, Long applicationId) {
		ApplicationModel application = own(recruiterId, applicationId);
		application.cancelInterview();
		return mapper.toSummary(application);
	}

	public FileStorageService.StoredFile readFile(Long recruiterId, Long applicationId, FileKind kind) {
		ParticipantModel participant = own(recruiterId, applicationId).getParticipant();
		return files.load(kind == FileKind.PHOTO ? participant.getPhoto_url() : participant.getCv_pdf_url());
	}

	private ApplicationModel own(Long recruiterId, Long applicationId) {
		recruiterService.getActiveRecruiter(recruiterId);
		return repository.findById(applicationId)
				.filter(application -> application.getOffer().getRecruiter().getId().equals(recruiterId))
				.filter(CandidateService::isActive)
				.orElseThrow(() -> new ResourceNotFoundException("Candidature introuvable avec id=" + applicationId));
	}

	/** Le profil d'un compte suspendu n'est plus communiqué. */
	private static boolean isActive(ApplicationModel application) {
		return application.getParticipant().getStatus() == AccountStatusEnum.APPROVED;
	}
}
