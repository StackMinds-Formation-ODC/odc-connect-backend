package com.stackminds.odc_connect.dto;

import java.util.List;

/**
 * Chiffres de la page « Statistiques » de l'administration. Les clés sont des valeurs d'énumération, des mois
 * ({@code 2026-12}) ou des tranches : le front les traduit.
 */
public record StatisticsResponseDTO(
		Participants participants,
		Companies companies,
		long interviews,
		List<Count> applicationsByStatus,
		List<Count> applicationsByMonth,
		List<Count> registrationsByMonth,
		List<Count> completion,
		List<Count> offersByStatus,
		List<Count> offersByType,
		List<TopOffer> topOffers,
		List<Count> participantSkills,
		List<Count> offerSkills) {

	public record Count(String key, long value) {
	}

	/**
	 * Du vivier à la candidature acceptée. {@code registered} et les étapes suivantes ne comptent que les
	 * participants reliés à un numéro du vivier.
	 */
	public record Participants(long vivier, long registered, long eligible, long applied, long accepted, long total,
			long revoked) {
	}

	public record Companies(long total, long active, long recruiting) {
	}

	public record TopOffer(String title, String companyName, long applications) {
	}
}
