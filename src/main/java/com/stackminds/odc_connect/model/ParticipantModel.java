package com.stackminds.odc_connect.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Participant (apprenant) ODC à la recherche d'opportunités.
 */
@Entity
@Table(name = "participants")
@PrimaryKeyJoinColumn(name = "id")
@Getter
@Setter
@NoArgsConstructor
public class ParticipantModel extends UserModel {

    @Column(nullable = false, unique = true, length = 50)
    private String matricule_odc;

    @Column(nullable = false, length = 100)
    private String first_name;

    @Column(nullable = false, length = 100)
    private String last_name;

    @Column(length = 2000)
    private String bio;

    @Column(length = 500)
    private String cv_pdf_url;

    @Column(nullable = false)
    private Integer completion_score = 0;

    @OneToMany(mappedBy = "participant", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ParticipantSkillModel> participant_skills = new ArrayList<>();

    @OneToMany(mappedBy = "participant")
    private List<CandidatureModel> candidatures = new ArrayList<>();

    /**
     * Recalcule le score de complétion du profil (0-100) : 5 critères pondérés à parts égales
     * (prénom, nom, bio, CV, au moins une compétence). Pondération à valider avec le cahier des charges.
     */
    public Integer calculateCompletionScore() {
        int filled = 0;
        if (first_name != null && !first_name.isBlank()) filled++;
        if (last_name != null && !last_name.isBlank()) filled++;
        if (bio != null && !bio.isBlank()) filled++;
        if (cv_pdf_url != null && !cv_pdf_url.isBlank()) filled++;
        if (!participant_skills.isEmpty()) filled++;
        this.completion_score = filled * 100 / 5;
        return completion_score;
    }
}
