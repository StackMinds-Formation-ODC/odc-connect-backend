package com.stackminds.odc_connect.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Offre d'emploi / stage publiée par un recruteur, soumise à modération par un administrateur.
 */
@Entity
@Table(name = "offers")
@Getter
@Setter
@NoArgsConstructor
public class OfferModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 5000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OfferTypeEnum type;

    /** Affiche de l'offre (nom du fichier enregistré) ; null : l'affiche par défaut est affichée. */
    @Column(name = "poster_url")
    private String poster_url;

    @Enumerated(EnumType.STRING)
    @Column(name = "presence_type", nullable = false, length = 20)
    private OfferPresenceTypeEnum presence_type;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "deadline", nullable = false)
    private LocalDate deadline;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private OfferStatusEnum status = OfferStatusEnum.PENDING_MODERATION;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime created_at;

    @Column(name = "moderated_at")
    private LocalDateTime moderated_at;

    @Column(name = "moderation_comment", length = 500)
    private String moderation_comment;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recruiter_id", nullable = false)
    private RecruiterModel recruiter;

    /** Administrateur ayant modéré l'offre (null tant qu'elle n'a pas été modérée). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "moderated_by")
    private AdminModel moderated_by;

    @OneToMany(mappedBy = "offer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OfferSkillModel> offer_skills = new ArrayList<>();

    @OneToMany(mappedBy = "offer")
    private List<ApplicationModel> applications = new ArrayList<>();

    /** Vrai si la date limite est strictement antérieure à aujourd'hui. */
    public Boolean isExpired() {
        return deadline != null && deadline.isBefore(LocalDate.now());
    }

    /** Passe l'offre publiée en EXPIRED si sa date limite est dépassée (appelée par le job de minuit). */
    public void expireAtMidnight() {
        if (status == OfferStatusEnum.PUBLISHED && isExpired()) {
            this.status = OfferStatusEnum.EXPIRED;
        }
    }
}
