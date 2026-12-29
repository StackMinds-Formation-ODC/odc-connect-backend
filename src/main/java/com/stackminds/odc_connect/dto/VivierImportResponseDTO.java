package com.stackminds.odc_connect.dto;

import java.util.List;

/**
 * Bilan d'un import dans le vivier. {@code alreadyPresent} compte aussi les numéros répétés dans le fichier ;
 * {@code rejected} ne détaille que les premières des {@code rejectedCount} lignes refusées.
 */
public record VivierImportResponseDTO(int added, int alreadyPresent, int rejectedCount, List<Rejected> rejected,
		long total) {

	/** Ligne telle que numérotée dans Excel, avec ce qu'elle contient. */
	public record Rejected(int row, String value) {
	}
}
