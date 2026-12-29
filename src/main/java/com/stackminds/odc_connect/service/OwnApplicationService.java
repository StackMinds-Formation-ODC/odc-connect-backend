package com.stackminds.odc_connect.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.model.ApplicationStatusEnum;
import com.stackminds.odc_connect.dto.ApplicationStatsResponseDTO;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.ApplicationRequestDTO;
import com.stackminds.odc_connect.dto.ApplicationResponseDTO;
import com.stackminds.odc_connect.dto.OfferResponseDTO;
import com.stackminds.odc_connect.dto.OwnApplicationDetailDTO;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.OfferMapper;
import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.model.ApplicationModel;
import com.stackminds.odc_connect.model.OfferModel;
import com.stackminds.odc_connect.model.OfferStatusEnum;
import com.stackminds.odc_connect.dto.OwnApplicationRequestDTO;
import com.stackminds.odc_connect.mapper.ApplicationMapper;
import com.stackminds.odc_connect.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Candidatures du participant connecté. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OwnApplicationService {

	private final ApplicationService applicationService;
	private final ApplicationRepository repository;
	private final ApplicationMapper mapper;
	private final ParticipantService participantService;
	private final OfferService offerService;
	private final OfferMapper offerMapper;

	public PageResponseDTO<ApplicationResponseDTO> list(Long participantId, Pageable pageable) {
		participantService.getActiveParticipant(participantId);
		return PageResponseDTO.from(repository
				.findByParticipantId(participantId, Paging.sorted(pageable, Sort.by(Sort.Direction.DESC, "id")))
				.map(mapper::toResponseDTO));
	}

	public ApplicationStatsResponseDTO stats(Long participantId) {
		participantService.getActiveParticipant(participantId);
		return new ApplicationStatsResponseDTO(repository.countByParticipantId(participantId),
				repository.countByParticipantIdAndStatus(participantId, ApplicationStatusEnum.APPROVED));
	}

	/** La candidature et l'offre visée, même expirée. */
	public OwnApplicationDetailDTO detail(Long participantId, Long applicationId) {
		ApplicationModel application = own(participantId, applicationId);
		OfferModel offer = application.getOffer();
		return new OwnApplicationDetailDTO(mapper.toResponseDTO(application),
				isReadable(offer) ? toParticipantDTO(offer) : null);
	}

	public FileStorageService.StoredFile readPoster(Long participantId, Long applicationId) {
		OfferModel offer = own(participantId, applicationId).getOffer();
		if (!isReadable(offer)) {
			throw new ResourceNotFoundException("Affiche indisponible");
		}
		return offerService.readPoster(offer.getId());
	}

	/** Retire la candidature : l'entreprise ne la voit plus et le participant peut postuler de nouveau. */
	@Transactional
	public void cancel(Long participantId, Long applicationId) {
		ApplicationModel application = own(participantId, applicationId);
		if (!application.isCancellable()) {
			throw new IllegalArgumentException(application.getStatus() == ApplicationStatusEnum.REJECTED
					? "Une candidature refusée ne peut pas être annulée"
					: "La date limite de l'offre est passée : la candidature ne peut plus être annulée");
		}
		repository.delete(application);
	}

	private ApplicationModel own(Long participantId, Long applicationId) {
		participantService.getActiveParticipant(participantId);
		return repository.findByIdAndParticipantId(applicationId, participantId)
				.orElseThrow(() -> new ResourceNotFoundException("Candidature introuvable avec id=" + applicationId));
	}

	/** Une offre modifiée ou retirée repart en modération : son nouveau contenu n'est pas encore validé. */
	private static boolean isReadable(OfferModel offer) {
		return (offer.getStatus() == OfferStatusEnum.PUBLISHED || offer.getStatus() == OfferStatusEnum.EXPIRED)
				&& offer.getRecruiter().getStatus() == AccountStatusEnum.APPROVED;
	}

	/** Les informations de modération restent entre l'administrateur et l'entreprise. */
	private OfferResponseDTO toParticipantDTO(OfferModel offer) {
		OfferResponseDTO dto = offerMapper.toResponseDTO(offer);
		dto.setModerationComment(null);
		dto.setModeratedById(null);
		return dto;
	}

	@Transactional
	public ApplicationResponseDTO apply(Long participantId, OwnApplicationRequestDTO request) {
		participantService.getActiveParticipant(participantId);
		String letter = request.coverLetter() == null || request.coverLetter().isBlank()
				? null : request.coverLetter().strip();
		return applicationService.apply(new ApplicationRequestDTO(participantId, request.offerId(), letter));
	}
}
