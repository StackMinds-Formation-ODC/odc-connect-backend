package com.stackminds.odc_connect.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Classe d'association Participant - Offer : la candidature d'un participant à une offre (une seule par couple).
 */
@Entity
@Table(
        name = "candidatures",
        uniqueConstraints = @UniqueConstraint(name = "uk_candidatures_participant_offer", columnNames = {"participant_id", "offer_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidatureModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "participant_id", nullable = false)
    private ParticipantModel participant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "offer_id", nullable = false)
    private OfferModel offer;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime applied_at;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CandidatureStatusEnum status = CandidatureStatusEnum.SENT;

    @Column(length = 5000)
    private String cover_letter;

    public void changeStatus(CandidatureStatusEnum newStatus) {
        this.status = newStatus;
    }
}
