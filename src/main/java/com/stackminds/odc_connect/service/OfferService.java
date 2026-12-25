package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.OfferModerationRequestDTO;
import com.stackminds.odc_connect.dto.OfferRequestDTO;
import com.stackminds.odc_connect.dto.OfferResponseDTO;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.OfferMapper;
import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.model.OfferModel;
import com.stackminds.odc_connect.model.OfferStatusEnum;
import com.stackminds.odc_connect.model.RecruiterModel;
import com.stackminds.odc_connect.repository.OfferRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OfferService {

    private final OfferRepository offerRepository;
    private final OfferMapper offerMapper;
    private final RecruiterService recruiterService;
    private final AdminService adminService;

    @Transactional
    public OfferResponseDTO createOffer(Long recruiterId, OfferRequestDTO requestDTO) {
        RecruiterModel recruiter = recruiterService.getRecruiterEntityById(recruiterId);
        if (recruiter.getStatus() != AccountStatusEnum.APPROVED) {
            throw new IllegalArgumentException("Le compte recruteur n'est pas validé");
        }
        OfferModel offer = offerMapper.toEntity(requestDTO);
        offer.setRecruiter(recruiter);
        return offerMapper.toResponseDTO(offerRepository.save(offer));
    }

    /** Les deux filtres sont facultatifs et cumulables. */
    public List<OfferResponseDTO> getOffers(OfferStatusEnum status, Long recruiterId) {
        List<OfferModel> offers;
        if (recruiterId != null) {
            offers = offerRepository.findByRecruiterId(recruiterId);
        } else if (status != null) {
            offers = offerRepository.findByStatus(status);
        } else {
            offers = offerRepository.findAll();
        }
        return offers.stream()
                .filter(offer -> status == null || offer.getStatus() == status)
                .map(offerMapper::toResponseDTO)
                .toList();
    }

    /** Toute modification renvoie l'offre en modération. */
    @Transactional
    public OfferResponseDTO updateOffer(Long id, OfferRequestDTO requestDTO) {
        OfferModel offer = getOfferEntityById(id);
        offerMapper.updateEntity(requestDTO, offer);
        resetModeration(offer);
        return offerMapper.toResponseDTO(offer);
    }

    @Transactional
    public OfferResponseDTO moderateOffer(Long id, Long adminId, OfferModerationRequestDTO requestDTO) {
        OfferModel offer = getOfferEntityById(id);
        OfferStatusEnum decision = requestDTO.getStatus();
        if (offer.getStatus() != OfferStatusEnum.PENDING_MODERATION) {
            throw new IllegalArgumentException("Cette offre n'est pas en attente de modération");
        }
        if (decision != OfferStatusEnum.PUBLISHED && decision != OfferStatusEnum.REJECTED) {
            throw new IllegalArgumentException("La décision doit être PUBLISHED ou REJECTED");
        }
        if (decision == OfferStatusEnum.REJECTED
                && (requestDTO.getComment() == null || requestDTO.getComment().isBlank())) {
            throw new IllegalArgumentException("Le motif est obligatoire pour refuser une offre");
        }
        if (decision == OfferStatusEnum.PUBLISHED && offer.getOffer_skills().isEmpty()) {
            throw new IllegalArgumentException("Une offre doit avoir au moins une compétence pour être publiée");
        }
        if (decision == OfferStatusEnum.PUBLISHED && offer.isExpired()) {
            throw new IllegalArgumentException("La date limite de l'offre est dépassée");
        }
        offer.setStatus(decision);
        offer.setModerated_by(adminService.getAdminEntityById(adminId));
        offer.setModerated_at(LocalDateTime.now());
        offer.setModeration_comment(requestDTO.getComment());
        return offerMapper.toResponseDTO(offer);
    }

    public void resetModeration(OfferModel offer) {
        offer.setStatus(OfferStatusEnum.PENDING_MODERATION);
        offer.setModerated_by(null);
        offer.setModerated_at(null);
        offer.setModeration_comment(null);
    }

    @Transactional
    public void deleteOffer(Long id) {
        offerRepository.delete(getOfferEntityById(id));
    }

    public OfferResponseDTO getOfferById(Long id) {
        return offerMapper.toResponseDTO(getOfferEntityById(id));
    }

    public OfferModel getOfferEntityById(Long id) {
        return offerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Offre introuvable avec id=" + id));
    }
}
