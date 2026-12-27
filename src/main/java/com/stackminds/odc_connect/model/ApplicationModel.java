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
        name = "applications",
        uniqueConstraints = @UniqueConstraint(name = "uk_applications_participant_offer", columnNames = {"participant_id", "offer_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationModel {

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
    @Column(name = "applied_at", nullable = false, updatable = false)
    private LocalDateTime applied_at;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ApplicationStatusEnum status = ApplicationStatusEnum.SENT;

    @Column(name = "cover_letter", length = 5000)
    private String cover_letter;

    public void changeStatus(ApplicationStatusEnum newStatus) {
        this.status = newStatus;
    }
}
