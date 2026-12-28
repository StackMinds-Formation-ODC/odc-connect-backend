package com.stackminds.odc_connect.dto;

/**
 * Détail d'une candidature du participant connecté.
 * {@code offer} est absente quand son contenu n'est pas (ou plus) validé par l'administrateur.
 */
public record OwnApplicationDetailDTO(ApplicationResponseDTO application, OfferResponseDTO offer) {
}
