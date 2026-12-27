package com.stackminds.odc_connect.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Classe d'association Offer - Skill : compétence exigée (obligatoire ou souhaitée) avec niveau minimal.
 */
@Entity
@Table(
        name = "offer_skills",
        uniqueConstraints = @UniqueConstraint(name = "uk_offer_skills_offer_skill", columnNames = {"offer_id", "skill_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OfferSkillModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "offer_id", nullable = false)
    private OfferModel offer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false)
    private SkillModel skill;

    @Column(name = "is_required", nullable = false)
    private Boolean is_required = true;

    @Column(name = "min_level")
    private Integer min_level;
}
