package com.stackminds.odc_connect.dto;

import java.time.LocalDateTime;

/** Entretien auquel un candidat est convoqué. */
public record InterviewDTO(LocalDateTime at, String location, String message) {
}
