package com.stackminds.odc_connect.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import com.stackminds.odc_connect.repository.OfferSpecifications;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.OfferModerationRequestDTO;
import com.stackminds.odc_connect.dto.OfferRequestDTO;
import com.stackminds.odc_connect.dto.OfferResponseDTO;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.OfferMapper;
import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.model.OfferModel;
import com.stackminds.odc_connect.model.OfferStatusEnum;
import com.stackminds.odc_connect.model.OfferTypeEnum;
import com.stackminds.odc_connect.model.RecruiterModel;
import com.stackminds.odc_connect.repository.OfferRepository;
import java.time.LocalDateTime;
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
    private final FileStorageService files;

    @Transactional
    public OfferResponseDTO createOffer(Long recruiterId, OfferRequestDTO requestDTO) {
        RecruiterModel recruiter = recruiterService.getRecruiterEntityById(recruiterId);
        if (recruiter.getStatus() != AccountStatusEnum.APPROVED) {
            throw new IllegalArgumentException("Le compte recruteur n'est pas validé");
        }
        checkFreelanceIsFromOdc(requestDTO.getType(), recruiter);
        OfferModel offer = offerMapper.toEntity(requestDTO);
        offer.setRecruiter(recruiter);
        return offerMapper.toResponseDTO(offerRepository.save(offer));
    }

    private static void checkFreelanceIsFromOdc(OfferTypeEnum type, RecruiterModel recruiter) {
        if (type == OfferTypeEnum.FREELANCE && !recruiter.isOdc()) {
            throw new IllegalArgumentException(
                    "Les offres freelance sont réservées à " + RecruiterModel.ODC_COMPANY_NAME);
        }
    }

    /** Les deux filtres sont facultatifs et cumulables ; les plus récentes d'abord. */
    public PageResponseDTO<OfferResponseDTO> getOffers(OfferStatusEnum status, Long recruiterId, Pageable pageable) {
        var filter = OfferSpecifications.ofRecruiter(recruiterId)
                .and(OfferSpecifications.displayedAs(status, LocalDate.now()));
        return PageResponseDTO.from(offerRepository
                .findAll(filter, Paging.sorted(pageable, Sort.by(Sort.Direction.DESC, "id")))
                .map(offerMapper::toResponseDTO));
    }

    /** Toute modification renvoie l'offre en modération. */
    @Transactional
    public OfferResponseDTO updateOffer(Long id, OfferRequestDTO requestDTO) {
        OfferModel offer = getOfferEntityById(id);
        checkFreelanceIsFromOdc(requestDTO.getType(), offer.getRecruiter());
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

    /** Retire une offre publiée : elle repart en attente, pour être republiée ou refusée. */
    @Transactional
    public OfferResponseDTO unpublishOffer(Long id) {
        OfferModel offer = getOfferEntityById(id);
        if (offer.getStatus() != OfferStatusEnum.PUBLISHED || offer.isExpired()) {
            throw new IllegalArgumentException("Seule une offre publiée et non expirée peut être dépubliée");
        }
        resetModeration(offer);
        return offerMapper.toResponseDTO(offer);
    }

    public void resetModeration(OfferModel offer) {
        offer.setStatus(OfferStatusEnum.PENDING_MODERATION);
        offer.setModerated_by(null);
        offer.setModerated_at(null);
        offer.setModeration_comment(null);
    }

    /** La nouvelle affiche renvoie l'offre en modération, comme toute modification. */
    @Transactional
    public OfferResponseDTO replacePoster(Long id, byte[] content) {
        OfferModel offer = getOfferEntityById(id);
        files.deleteAfterCommit(offer.getPoster_url());
        offer.setPoster_url(files.store(FileKind.POSTER, content));
        resetModeration(offer);
        return offerMapper.toResponseDTO(offer);
    }

    /** L'offre revient à l'affiche par défaut. */
    @Transactional
    public OfferResponseDTO removePoster(Long id) {
        OfferModel offer = getOfferEntityById(id);
        files.deleteAfterCommit(offer.getPoster_url());
        offer.setPoster_url(null);
        resetModeration(offer);
        return offerMapper.toResponseDTO(offer);
    }

    public FileStorageService.StoredFile readPoster(Long id) {
        return files.load(getOfferEntityById(id).getPoster_url());
    }

    @Transactional
    public void deleteOffer(Long id) {
        OfferModel offer = getOfferEntityById(id);
        files.deleteAfterCommit(offer.getPoster_url());
        offerRepository.delete(offer);
    }

    public OfferResponseDTO getOfferById(Long id) {
        return offerMapper.toResponseDTO(getOfferEntityById(id));
    }

    public OfferModel getOfferEntityById(Long id) {
        return offerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Offre introuvable avec id=" + id));
    }
}
