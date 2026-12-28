package com.stackminds.odc_connect.dto;

/** Compteurs des offres d'une entreprise ; {@code published} ne compte pas les offres expirées. */
public record OfferStatsResponseDTO(long total, long published, long pending, long rejected) {
}
