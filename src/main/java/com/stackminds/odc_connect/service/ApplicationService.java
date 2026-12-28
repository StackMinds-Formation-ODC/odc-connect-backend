package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.AdminApplicationDTO;
import com.stackminds.odc_connect.dto.ApplicationRequestDTO;
import com.stackminds.odc_connect.dto.ApplicationResponseDTO;
import com.stackminds.odc_connect.dto.ApplicationStatusRequestDTO;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.exception.ProfileIncompleteException;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.ApplicationMapper;
import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.model.ApplicationModel;
import com.stackminds.odc_connect.model.ApplicationStatusEnum;
import com.stackminds.odc_connect.model.OfferModel;
import com.stackminds.odc_connect.model.OfferStatusEnum;
import com.stackminds.odc_connect.model.ParticipantModel;
import com.stackminds.odc_connect.repository.ApplicationRepository;
import java.util.EnumSet;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApplicationService {

    /** Score de complétion du profil en dessous duquel on ne peut pas postuler. */
    static final int MIN_COMPLETION = 50;

    private final ApplicationRepository applicationRepository;
    private final ApplicationMapper applicationMapper;
    private final ParticipantService participantService;
    private final OfferService offerService;

    @Transactional
    public ApplicationResponseDTO apply(ApplicationRequestDTO requestDTO) {
        ParticipantModel participant = participantService.getParticipantEntityById(requestDTO.getParticipantId());
        OfferModel offer = offerService.getOfferEntityById(requestDTO.getOfferId());
        if (participant.getStatus() != AccountStatusEnum.APPROVED) {
            throw new IllegalArgumentException("Le compte participant n'est pas validé");
        }
        if (offer.getStatus() != OfferStatusEnum.PUBLISHED || offer.isExpired()
                || offer.getRecruiter().getStatus() != AccountStatusEnum.APPROVED) {
            throw new IllegalArgumentException("Cette offre n'est pas ouverte aux candidatures");
        }
        if (participant.getCompletion_score() < MIN_COMPLETION) {
            throw new ProfileIncompleteException("Complétez votre profil à " + MIN_COMPLETION
                    + " % minimum pour postuler (il est à " + participant.getCompletion_score() + " %).");
        }
        if (applicationRepository.existsByParticipantIdAndOfferId(participant.getId(), offer.getId())) {
            throw new DuplicateResourceException("Vous avez déjà postulé à cette offre");
        }
        ApplicationModel saved = applicationRepository.save(
                applicationMapper.toEntity(requestDTO, participant, offer));
        return applicationMapper.toResponseDTO(saved);
    }

    /** Toutes les candidatures, les plus récentes d'abord ; {@code status} absent : tous les statuts. */
    public PageResponseDTO<AdminApplicationDTO> search(String search, ApplicationStatusEnum status,
            Pageable pageable) {
        Pageable bounded = Paging.sorted(pageable, Sort.by(Sort.Direction.DESC, "id"));
        var statuses = status == null ? EnumSet.allOf(ApplicationStatusEnum.class) : EnumSet.of(status);
        return PageResponseDTO.from(applicationRepository.search(search.strip(), statuses, bounded)
                .map(applicationMapper::toAdminDTO));
    }

    public PageResponseDTO<ApplicationResponseDTO> getByParticipant(Long participantId, Pageable pageable) {
        participantService.getParticipantEntityById(participantId);
        return PageResponseDTO.from(applicationRepository.findByParticipantId(participantId, Paging.sorted(pageable, Sort.by(Sort.Direction.DESC, "id")))
                .map(applicationMapper::toResponseDTO));
    }

    public PageResponseDTO<ApplicationResponseDTO> getByOffer(Long offerId, Pageable pageable) {
        offerService.getOfferEntityById(offerId);
        return PageResponseDTO.from(applicationRepository.findByOfferId(offerId, Paging.sorted(pageable, Sort.by(Sort.Direction.DESC, "id")))
                .map(applicationMapper::toResponseDTO));
    }

    /** Envoyée -> vue -> décision ; une décision peut être corrigée. */
    @Transactional
    public ApplicationResponseDTO changeStatus(Long id, ApplicationStatusRequestDTO requestDTO) {
        ApplicationModel application = getApplicationEntityById(id);
        ApplicationStatusEnum target = requestDTO.getStatus();
        boolean unread = application.getStatus() == ApplicationStatusEnum.SENT;
        if (target == ApplicationStatusEnum.SENT || unread != (target == ApplicationStatusEnum.VIEWED)) {
            throw new IllegalArgumentException(
                    "Changement de statut impossible : " + application.getStatus() + " -> " + target);
        }
        application.changeStatus(target);
        return applicationMapper.toResponseDTO(application);
    }

    public ApplicationResponseDTO getApplicationById(Long id) {
        return applicationMapper.toResponseDTO(getApplicationEntityById(id));
    }

    public ApplicationModel getApplicationEntityById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidature introuvable avec id=" + id));
    }
}
