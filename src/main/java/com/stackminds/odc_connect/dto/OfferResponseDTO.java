package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.OfferPresenceTypeEnum;
import com.stackminds.odc_connect.model.OfferStatusEnum;
import com.stackminds.odc_connect.model.OfferTypeEnum;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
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
public class OfferResponseDTO {

    private Long id;
    private String title;
    private String description;
    private OfferTypeEnum type;
    private String posterUrl;
    private OfferPresenceTypeEnum presenceType;
    private String city;
    private LocalDate deadline;
    private OfferStatusEnum status;
    private LocalDateTime createdAt;
    private LocalDateTime moderatedAt;
    private String moderationComment;
    private Long recruiterId;
    private String companyName;
    private Long moderatedById;
    private List<String> skills;
    /** Renseigné pour les seules offres publiées auxquelles le participant connecté a postulé. */
    private SentApplicationDTO application;
}
