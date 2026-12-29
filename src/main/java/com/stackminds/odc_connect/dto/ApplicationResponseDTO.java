package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.ApplicationStatusEnum;
import com.stackminds.odc_connect.model.OfferTypeEnum;
import java.time.LocalDateTime;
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
public class ApplicationResponseDTO {

    private Long id;
    private Long participantId;
    private Long offerId;
    private String offerTitle;
    private OfferTypeEnum offerType;
    private String companyName;
    private LocalDateTime appliedAt;
    private ApplicationStatusEnum status;
    private String coverLetter;
    /** Absent tant que le candidat n'est pas convoqué. */
    private InterviewDTO interview;
    /** Le participant peut encore annuler sa candidature. */
    private boolean cancellable;
}
