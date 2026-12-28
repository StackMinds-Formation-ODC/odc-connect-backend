package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.OfferModel;
import com.stackminds.odc_connect.model.OfferStatusEnum;
import java.time.LocalDate;
import org.springframework.data.jpa.domain.Specification;

/** Filtres facultatifs de la liste des offres ; {@code null} : pas de filtre. */
public final class OfferSpecifications {

    public static Specification<OfferModel> ofRecruiter(Long recruiterId) {
        return recruiterId == null ? Specification.unrestricted()
                : (offer, query, builder) -> builder.equal(offer.get("recruiter").get("id"), recruiterId);
    }

    /** Statut tel qu'il est affiché : une offre publiée dont la date limite est passée compte comme expirée. */
    public static Specification<OfferModel> displayedAs(OfferStatusEnum status, LocalDate today) {
        if (status == null) {
            return Specification.unrestricted();
        }
        Specification<OfferModel> stored = (offer, query, builder) -> builder.equal(offer.get("status"), status);
        Specification<OfferModel> published =
                (offer, query, builder) -> builder.equal(offer.get("status"), OfferStatusEnum.PUBLISHED);
        Specification<OfferModel> past =
                (offer, query, builder) -> builder.lessThan(offer.get("deadline"), today);
        return switch (status) {
            case PUBLISHED -> stored.and(Specification.not(past));
            case EXPIRED -> stored.or(published.and(past));
            default -> stored;
        };
    }

    private OfferSpecifications() {
    }
}
