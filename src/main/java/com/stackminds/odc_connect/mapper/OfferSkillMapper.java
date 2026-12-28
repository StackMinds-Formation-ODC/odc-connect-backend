package com.stackminds.odc_connect.mapper;

import com.stackminds.odc_connect.dto.OfferSkillRequestDTO;
import com.stackminds.odc_connect.dto.OfferSkillResponseDTO;
import com.stackminds.odc_connect.model.OfferModel;
import com.stackminds.odc_connect.model.OfferSkillModel;
import com.stackminds.odc_connect.model.SkillModel;
import org.springframework.stereotype.Component;

@Component
public class OfferSkillMapper {

    public OfferSkillModel toEntity(OfferSkillRequestDTO dto, OfferModel offer, SkillModel skill) {
        OfferSkillModel offerSkill = new OfferSkillModel();
        offerSkill.setOffer(offer);
        offerSkill.setSkill(skill);
        updateEntity(dto, offerSkill);
        return offerSkill;
    }

    public void updateEntity(OfferSkillRequestDTO dto, OfferSkillModel offerSkill) {
        offerSkill.setIs_required(dto.getRequired());
        offerSkill.setMin_level(dto.getMinLevel());
    }

    public OfferSkillResponseDTO toResponseDTO(OfferSkillModel os) {
        return OfferSkillResponseDTO.builder()
                .id(os.getId())
                .offerId(os.getOffer().getId())
                .skillId(os.getSkill().getId())
                .skillName(os.getSkill().getName())
                .required(os.getIs_required())
                .minLevel(os.getMin_level())
                .build();
    }
}
