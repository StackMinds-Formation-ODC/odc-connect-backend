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
        uniqueConstraints = @UniqueConstraint(name = "uk_offer_skills_offer_skill", columnNames = {"id_offre", "id_competence"})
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
    @JoinColumn(name = "id_offre", nullable = false)
    private OfferModel offer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_competence", nullable = false)
    private SkillModel skill;

    @Column(name = "est_obligatoire", nullable = false)
    private Boolean is_required = true;

    @Column(name = "niveau_minimal")
    private Integer min_level;
}
