package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.ApplicationRequestDTO;
import com.stackminds.odc_connect.dto.ApplicationResponseDTO;
import com.stackminds.odc_connect.dto.ApplicationStatusRequestDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.ApplicationMapper;
import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.model.ApplicationModel;
import com.stackminds.odc_connect.model.ApplicationStatusEnum;
import com.stackminds.odc_connect.model.OfferModel;
import com.stackminds.odc_connect.model.OfferStatusEnum;
import com.stackminds.odc_connect.model.ParticipantModel;
import com.stackminds.odc_connect.repository.ApplicationRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApplicationService {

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
        if (offer.getStatus() != OfferStatusEnum.PUBLISHED || offer.isExpired()) {
            throw new IllegalArgumentException("Cette offre n'est pas ouverte aux candidatures");
        }
        if (applicationRepository.existsByParticipantIdAndOfferId(participant.getId(), offer.getId())) {
            throw new DuplicateResourceException("Vous avez déjà postulé à cette offre");
        }
        ApplicationModel saved = applicationRepository.save(
                applicationMapper.toEntity(requestDTO, participant, offer));
        return applicationMapper.toResponseDTO(saved);
    }

    public List<ApplicationResponseDTO> getByParticipant(Long participantId) {
        participantService.getParticipantEntityById(participantId);
        return applicationRepository.findByParticipantId(participantId).stream()
                .map(applicationMapper::toResponseDTO).toList();
    }

    public List<ApplicationResponseDTO> getByOffer(Long offerId) {
        offerService.getOfferEntityById(offerId);
        return applicationRepository.findByOfferId(offerId).stream().map(applicationMapper::toResponseDTO).toList();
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
