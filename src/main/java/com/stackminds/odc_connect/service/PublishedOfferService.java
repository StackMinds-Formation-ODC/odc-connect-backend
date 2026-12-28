package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.OfferResponseDTO;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.OfferMapper;
import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.model.OfferModel;
import com.stackminds.odc_connect.model.OfferStatusEnum;
import com.stackminds.odc_connect.repository.OfferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

/** Offres visibles des participants : publiées par l'admin, non expirées, d'une entreprise active. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PublishedOfferService {

	private final OfferRepository offerRepository;
	private final OfferService offerService;
	private final OfferMapper offerMapper;
	private final ParticipantService participantService;

	public List<OfferResponseDTO> list(Long participantId) {
		participantService.getActiveParticipant(participantId);
		return offerRepository.findByStatus(OfferStatusEnum.PUBLISHED).stream()
				.filter(PublishedOfferService::isVisible)
				.sorted(Comparator.comparing(OfferModel::getId).reversed())
				.map(this::toPublicDTO)
				.toList();
	}

	public FileStorageService.StoredFile readPoster(Long participantId, Long offerId) {
		participantService.getActiveParticipant(participantId);
		if (!isVisible(offerService.getOfferEntityById(offerId))) {
			throw new ResourceNotFoundException("Offre introuvable avec id=" + offerId);
		}
		return offerService.readPoster(offerId);
	}

	private static boolean isVisible(OfferModel offer) {
		return offer.getStatus() == OfferStatusEnum.PUBLISHED && !offer.isExpired()
				&& offer.getRecruiter().getStatus() == AccountStatusEnum.APPROVED;
	}

	/** Les informations de modération restent entre l'administrateur et l'entreprise. */
	private OfferResponseDTO toPublicDTO(OfferModel offer) {
		OfferResponseDTO dto = offerMapper.toResponseDTO(offer);
		dto.setModerationComment(null);
		dto.setModeratedById(null);
		return dto;
	}
}
