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
        uniqueConstraints = @UniqueConstraint(name = "uk_candidatures_participant_offer", columnNames = {"id_participant", "id_offre"})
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
    @JoinColumn(name = "id_participant", nullable = false)
    private ParticipantModel participant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_offre", nullable = false)
    private OfferModel offer;

    @CreationTimestamp
    @Column(name = "date_candidature", nullable = false, updatable = false)
    private LocalDateTime applied_at;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 20)
    private CandidatureStatusEnum status = CandidatureStatusEnum.SENT;

    @Column(name = "lettre_motivation", length = 5000)
    private String cover_letter;

    public void changeStatus(CandidatureStatusEnum newStatus) {
        this.status = newStatus;
    }
}
