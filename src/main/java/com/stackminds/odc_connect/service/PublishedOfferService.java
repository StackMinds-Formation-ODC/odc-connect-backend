package com.stackminds.odc_connect.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import java.util.stream.Collectors;
import java.util.Set;
import java.util.Map;
import java.util.Locale;
import java.util.EnumSet;
import java.time.LocalDate;
import com.stackminds.odc_connect.repository.ApplicationRepository;
import com.stackminds.odc_connect.model.OfferPresenceTypeEnum;
import com.stackminds.odc_connect.model.OfferTypeEnum;
import com.stackminds.odc_connect.dto.SentApplicationDTO;
import com.stackminds.odc_connect.dto.PageResponseDTO;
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

import java.util.List;

/** Offres visibles des participants : publiées par l'admin, non expirées, d'une entreprise active. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PublishedOfferService {

	private static final Map<OfferPresenceTypeEnum, String> PRESENCE_NAMES = Map.of(
			OfferPresenceTypeEnum.REMOTE_WORK, "télétravail", OfferPresenceTypeEnum.PART_TIME, "temps partiel");

	private final ApplicationRepository applicationRepository;
	private final OfferRepository offerRepository;
	private final OfferService offerService;
	private final OfferMapper offerMapper;
	private final ParticipantService participantService;

	/** {@code type} absent : tous les types ; les plus récentes d'abord. */
	public PageResponseDTO<OfferResponseDTO> search(Long participantId, String search, OfferTypeEnum type,
			Pageable pageable) {
		participantService.getActiveParticipant(participantId);
		String term = search.strip();
		Page<OfferModel> page = offerRepository.searchVisible(term,
				type == null ? EnumSet.allOf(OfferTypeEnum.class) : EnumSet.of(type), presencesNamed(term),
				OfferStatusEnum.PUBLISHED, AccountStatusEnum.APPROVED, LocalDate.now(),
				Paging.sorted(pageable, Sort.by(Sort.Direction.DESC, "id")));
		Map<Long, SentApplicationDTO> sent = sentAmong(participantId, page.getContent());
		return PageResponseDTO.from(page.map(offer -> toPublicDTO(offer, sent.get(offer.getId()))));
	}

	/** Les participants cherchent aussi « télétravail » ou « temps partiel », tels qu'ils les lisent. */
	private static Set<OfferPresenceTypeEnum> presencesNamed(String term) {
		String wanted = term.toLowerCase(Locale.FRENCH);
		Set<OfferPresenceTypeEnum> found = EnumSet.noneOf(OfferPresenceTypeEnum.class);
		PRESENCE_NAMES.forEach((presence, name) -> {
			if (!wanted.isEmpty() && name.contains(wanted)) {
				found.add(presence);
			}
		});
		return found;
	}

	private Map<Long, SentApplicationDTO> sentAmong(Long participantId, List<OfferModel> offers) {
		List<Long> ids = offers.stream().map(OfferModel::getId).toList();
		return applicationRepository.findByParticipantIdAndOfferIdIn(participantId, ids).stream()
				.collect(Collectors.toMap(application -> application.getOffer().getId(),
						application -> new SentApplicationDTO(application.getApplied_at(), application.getStatus())));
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
	private OfferResponseDTO toPublicDTO(OfferModel offer, SentApplicationDTO application) {
		OfferResponseDTO dto = offerMapper.toResponseDTO(offer);
		dto.setModerationComment(null);
		dto.setModeratedById(null);
		dto.setApplication(application);
		return dto;
	}
}
