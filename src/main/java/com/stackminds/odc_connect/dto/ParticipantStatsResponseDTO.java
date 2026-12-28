package com.stackminds.odc_connect.dto;

/** Compteurs du tableau de bord, calculés sur tous les participants. */
public record ParticipantStatsResponseDTO(long total, long active, long revoked) {
}
