package com.stackminds.odc_connect.mapper;

import com.stackminds.odc_connect.dto.OfferRequestDTO;
import com.stackminds.odc_connect.dto.OfferResponseDTO;
import com.stackminds.odc_connect.model.OfferModel;
import org.springframework.stereotype.Component;

@Component
public class OfferMapper {

    public OfferModel toEntity(OfferRequestDTO dto) {
        OfferModel offer = new OfferModel();
        updateEntity(dto, offer);
        return offer;
    }

    public void updateEntity(OfferRequestDTO dto, OfferModel offer) {
        offer.setTitle(dto.getTitle());
        offer.setDescription(dto.getDescription());
        offer.setType(dto.getType());
        offer.setPresence_type(dto.getPresenceType());
        offer.setCity(dto.getCity());
        offer.setDeadline(dto.getDeadline());
    }

    public OfferResponseDTO toResponseDTO(OfferModel offer) {
        return OfferResponseDTO.builder()
                .id(offer.getId())
                .title(offer.getTitle())
                .description(offer.getDescription())
                .type(offer.getType())
                .posterUrl(offer.getPoster_url())
                .presenceType(offer.getPresence_type())
                .city(offer.getCity())
                .deadline(offer.getDeadline())
                .status(offer.getStatus())
                .createdAt(offer.getCreated_at())
                .moderatedAt(offer.getModerated_at())
                .moderationComment(offer.getModeration_comment())
                .recruiterId(offer.getRecruiter().getId())
                .companyName(offer.getRecruiter().getCompany_name())
                .moderatedById(offer.getModerated_by() != null ? offer.getModerated_by().getId() : null)
                .skills(offer.getOffer_skills().stream().map(item -> item.getSkill().getName()).sorted().toList())
                .build();
    }
}
