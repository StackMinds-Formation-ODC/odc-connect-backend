package com.stackminds.odc_connect.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.OfferSkillRequestDTO;
import com.stackminds.odc_connect.dto.OfferSkillResponseDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.OfferSkillMapper;
import com.stackminds.odc_connect.model.OfferModel;
import com.stackminds.odc_connect.model.OfferSkillModel;
import com.stackminds.odc_connect.model.SkillModel;
import com.stackminds.odc_connect.repository.OfferSkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OfferSkillService {

    private final OfferSkillRepository offerSkillRepository;
    private final OfferSkillMapper offerSkillMapper;
    private final OfferService offerService;
    private final SkillService skillService;

    @Transactional
    public OfferSkillResponseDTO addSkill(OfferSkillRequestDTO requestDTO) {
        OfferModel offer = offerService.getOfferEntityById(requestDTO.getOfferId());
        SkillModel skill = skillService.getSkillEntityById(requestDTO.getSkillId());
        if (offerSkillRepository.existsByOfferIdAndSkillId(offer.getId(), skill.getId())) {
            throw new DuplicateResourceException("Cette compétence est déjà demandée par l'offre");
        }
        OfferSkillModel saved = offerSkillRepository.save(offerSkillMapper.toEntity(requestDTO, offer, skill));
        offerService.resetModeration(offer);
        return offerSkillMapper.toResponseDTO(saved);
    }

    public PageResponseDTO<OfferSkillResponseDTO> getSkillsByOffer(Long offerId, Pageable pageable) {
        offerService.getOfferEntityById(offerId);
        return PageResponseDTO.from(offerSkillRepository.findByOfferId(offerId, Paging.sorted(pageable, Sort.by("id")))
                .map(offerSkillMapper::toResponseDTO));
    }

    @Transactional
    public OfferSkillResponseDTO updateOfferSkill(Long id, OfferSkillRequestDTO requestDTO) {
        OfferSkillModel offerSkill = getOfferSkillEntityById(id);
        offerSkillMapper.updateEntity(requestDTO, offerSkill);
        offerService.resetModeration(offerSkill.getOffer());
        return offerSkillMapper.toResponseDTO(offerSkill);
    }

    @Transactional
    public void removeSkill(Long id) {
        OfferSkillModel offerSkill = getOfferSkillEntityById(id);
        offerService.resetModeration(offerSkill.getOffer());
        offerSkillRepository.delete(offerSkill);
    }

    public OfferSkillResponseDTO getOfferSkillById(Long id) {
        return offerSkillMapper.toResponseDTO(getOfferSkillEntityById(id));
    }

    public OfferSkillModel getOfferSkillEntityById(Long id) {
        return offerSkillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compétence de l'offre introuvable avec id=" + id));
    }
}
