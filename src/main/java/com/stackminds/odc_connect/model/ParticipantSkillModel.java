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
        uniqueConstraints = @UniqueConstraint(name = "uk_participant_skills_participant_skill", columnNames = {"participant_id", "skill_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantSkillModel implements ProfileItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "participant_id", nullable = false)
    private ParticipantModel participant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false)
    private SkillModel skill;

    @Column(name = "level", nullable = false)
    private Integer level;

    @Column(name = "years_experience", nullable = false)
    private Integer years_experience = 0;
}
