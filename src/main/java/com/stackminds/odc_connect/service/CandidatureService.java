package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.CandidatureRequestDTO;
import com.stackminds.odc_connect.dto.CandidatureResponseDTO;
import com.stackminds.odc_connect.dto.CandidatureStatusRequestDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.CandidatureMapper;
import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.model.CandidatureModel;
import com.stackminds.odc_connect.model.CandidatureStatusEnum;
import com.stackminds.odc_connect.model.OfferModel;
import com.stackminds.odc_connect.model.OfferStatusEnum;
import com.stackminds.odc_connect.model.ParticipantModel;
import com.stackminds.odc_connect.repository.CandidatureRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CandidatureService {

    private final CandidatureRepository candidatureRepository;
    private final CandidatureMapper candidatureMapper;
    private final ParticipantService participantService;
    private final OfferService offerService;

    @Transactional
    public CandidatureResponseDTO apply(CandidatureRequestDTO requestDTO) {
        ParticipantModel participant = participantService.getParticipantEntityById(requestDTO.getParticipantId());
        OfferModel offer = offerService.getOfferEntityById(requestDTO.getOfferId());
        if (participant.getStatus() != AccountStatusEnum.APPROVED) {
            throw new IllegalArgumentException("Le compte participant n'est pas validé");
        }
        if (offer.getStatus() != OfferStatusEnum.PUBLISHED || offer.isExpired()) {
            throw new IllegalArgumentException("Cette offre n'est pas ouverte aux candidatures");
        }
        if (candidatureRepository.existsByParticipantIdAndOfferId(participant.getId(), offer.getId())) {
            throw new DuplicateResourceException("Vous avez déjà postulé à cette offre");
        }
        CandidatureModel saved = candidatureRepository.save(
                candidatureMapper.toEntity(requestDTO, participant, offer));
        return candidatureMapper.toResponseDTO(saved);
    }

    public List<CandidatureResponseDTO> getByParticipant(Long participantId) {
        participantService.getParticipantEntityById(participantId);
        return candidatureRepository.findByParticipantId(participantId).stream()
                .map(candidatureMapper::toResponseDTO).toList();
    }

    public List<CandidatureResponseDTO> getByOffer(Long offerId) {
        offerService.getOfferEntityById(offerId);
        return candidatureRepository.findByOfferId(offerId).stream().map(candidatureMapper::toResponseDTO).toList();
    }

    /** Envoyée -> vue -> décision ; une décision peut être corrigée. */
    @Transactional
    public CandidatureResponseDTO changeStatus(Long id, CandidatureStatusRequestDTO requestDTO) {
        CandidatureModel candidature = getCandidatureEntityById(id);
        CandidatureStatusEnum target = requestDTO.getStatus();
        boolean unread = candidature.getStatus() == CandidatureStatusEnum.SENT;
        if (target == CandidatureStatusEnum.SENT || unread != (target == CandidatureStatusEnum.VIEWED)) {
            throw new IllegalArgumentException(
                    "Changement de statut impossible : " + candidature.getStatus() + " -> " + target);
        }
        candidature.changeStatus(target);
        return candidatureMapper.toResponseDTO(candidature);
    }

    public CandidatureResponseDTO getCandidatureById(Long id) {
        return candidatureMapper.toResponseDTO(getCandidatureEntityById(id));
    }

    public CandidatureModel getCandidatureEntityById(Long id) {
        return candidatureRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidature introuvable avec id=" + id));
    }
}
