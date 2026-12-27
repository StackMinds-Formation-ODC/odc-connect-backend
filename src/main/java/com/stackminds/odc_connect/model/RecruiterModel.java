package com.stackminds.odc_connect.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Recruteur (entreprise) qui publie des offres.
 */
@Entity
@Table(name = "recruiters")
@PrimaryKeyJoinColumn(name = "id")
@Getter
@Setter
@NoArgsConstructor
public class RecruiterModel extends UserModel {

    @Column(name = "nom_entreprise", nullable = false, length = 150)
    private String company_name;

    @Column(name = "logo_entreprise", length = 500)
    private String company_logo;

    @Column(name = "secteur", length = 100)
    private String sector;

    @Column(name = "site_web", length = 255)
    private String website;

    @Column(name = "est_approuve", nullable = false)
    private Boolean is_approved = false;

    @OneToMany(mappedBy = "recruiter")
    private List<OfferModel> offers = new ArrayList<>();
}
