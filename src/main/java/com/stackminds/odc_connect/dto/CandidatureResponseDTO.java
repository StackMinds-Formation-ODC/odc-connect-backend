package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.CandidatureStatusEnum;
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
public class CandidatureResponseDTO {

    private Long id;
    private Long participantId;
    private Long offerId;
    private String offerTitle;
    private LocalDateTime appliedAt;
    private CandidatureStatusEnum status;
    private String coverLetter;
}
