package com.stackminds.odc_connect.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OfferSkillResponseDTO {

    private Long id;
    private Long offerId;
    private Long skillId;
    private String skillName;
    private Boolean required;
    private Integer minLevel;
}
