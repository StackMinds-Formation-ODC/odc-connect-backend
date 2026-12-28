package com.stackminds.odc_connect.dto;

import com.stackminds.odc_connect.model.ApplicationStatusEnum;
import java.time.LocalDateTime;

/** La candidature du participant connecté à une offre publiée. */
public record SentApplicationDTO(LocalDateTime appliedAt, ApplicationStatusEnum status) {
}
