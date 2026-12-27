package com.stackminds.odc_connect.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Classe d'association Participant - Skill : niveau et années d'expérience.
 * La limite de 1 à 15 compétences par participant est une règle métier vérifiée en service.
 */
@Entity
@Table(
        name = "participant_skills",
        uniqueConstraints = @UniqueConstraint(name = "uk_participant_skills_participant_skill", columnNames = {"id_participant", "id_competence"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantSkillModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_participant", nullable = false)
    private ParticipantModel participant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_competence", nullable = false)
    private SkillModel skill;

    @Column(name = "niveau", nullable = false)
    private Integer level;

    @Column(name = "annees_experience", nullable = false)
    private Integer years_experience = 0;
}
