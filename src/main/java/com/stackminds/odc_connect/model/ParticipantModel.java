package com.stackminds.odc_connect.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Arrays;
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

    @Column(unique = true, length = 50)
    private String odc_registration_number;

    /** Entrée du vivier portant le même numéro (null si le numéro n'y figure pas). */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vivier_id", unique = true)
    private VivierModel vivier;

    @Column(name = "first_name", nullable = false, length = 100)
    private String first_name;

    @Column(name = "last_name", nullable = false, length = 100)
    private String last_name;

    @Column(name = "bio", length = 2000)
    private String bio;

    @Column(name = "cv_pdf_url", length = 500)
    private String cv_pdf_url;

    /** Nom du fichier enregistré sur le serveur, comme cv_pdf_url. */
    @Column(name = "photo_url", length = 500)
    private String photo_url;

    @Column(name = "job", length = 150)
    private String job;

    @Column(name = "center_of_interest", length = 500)
    private String center_of_interest;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "whatsapp_phone", length = 20)
    private String whatsapp_phone;

    @Column(name = "github_url", length = 255)
    private String github_url;

    @Column(name = "linkedin_url", length = 255)
    private String linkedin_url;

    @Column(name = "completion_score", nullable = false)
    private Integer completion_score = 0;

    @OneToMany(mappedBy = "participant", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ParticipantSkillModel> participant_skills = new ArrayList<>();

    @OneToMany(mappedBy = "participant", cascade = CascadeType.REMOVE)
    private List<ApplicationModel> applications = new ArrayList<>();

    /**
     * Recalcule le score de complétion du profil (0-100). Toutes les informations personnelles et
     * professionnelles comptent à parts égales ; une liste compte dès sa première entrée.
     *
     * @param lists une valeur par liste du profil : contient-elle au moins une entrée ?
     */
    public void calculateCompletionScore(boolean... lists) {
        String[] values = {first_name, last_name, getPhone(), getEmail(), photo_url, job, bio, city,
                center_of_interest, whatsapp_phone, github_url, linkedin_url, cv_pdf_url};
        int filled = (int) Arrays.stream(values).filter(value -> value != null && !value.isBlank()).count();
        for (boolean list : lists) {
            if (list) filled++;
        }
        this.completion_score = filled * 100 / (values.length + lists.length);
    }
}
