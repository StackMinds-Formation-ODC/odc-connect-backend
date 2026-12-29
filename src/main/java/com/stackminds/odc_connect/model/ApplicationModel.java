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

    /** Entretien auquel le candidat est convoqué ; date et lieu absents : aucun. */
    @Column(name = "interview_at")
    private LocalDateTime interview_at;

    @Column(name = "interview_location", length = 255)
    private String interview_location;

    @Column(name = "interview_message", length = 2000)
    private String interview_message;

    /** Annulable jusqu'à la date limite de l'offre comprise ; un refus est définitif. */
    public boolean isCancellable() {
        return status != ApplicationStatusEnum.REJECTED && !offer.isExpired();
    }

    /** Un refus annule l'entretien prévu. */
    public void changeStatus(ApplicationStatusEnum newStatus) {
        this.status = newStatus;
        if (newStatus == ApplicationStatusEnum.REJECTED) {
            cancelInterview();
        }
    }

    /** Convoquer présélectionne le candidat, sauf s'il est déjà accepté. */
    public void scheduleInterview(LocalDateTime at, String location, String message) {
        if (status == ApplicationStatusEnum.REJECTED) {
            throw new IllegalArgumentException("Une candidature refusée ne peut pas être convoquée");
        }
        if (status != ApplicationStatusEnum.APPROVED) {
            status = ApplicationStatusEnum.SHORTLISTED;
        }
        this.interview_at = at;
        this.interview_location = location;
        this.interview_message = message;
    }

    public void cancelInterview() {
        this.interview_at = null;
        this.interview_location = null;
        this.interview_message = null;
    }
}
