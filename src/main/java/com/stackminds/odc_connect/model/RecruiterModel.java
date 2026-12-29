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

    /** Nom sous lequel Orange Digital Center publie ; seul autorisé pour les offres freelance. */
    public static final String ODC_COMPANY_NAME = "Orange Digital Center";

    @Column(name = "company_name", nullable = false, length = 150)
    private String company_name;

    @Column(name = "company_logo", length = 500)
    private String company_logo;

    @Column(name = "sector", length = 100)
    private String sector;

    @Column(name = "website", length = 255)
    private String website;

    @Column(name = "is_approved", nullable = false)
    private Boolean is_approved = false;

    /** Recopie de la résiliation, pour que la base libère le nom de l'entreprise. */
    @Column(name = "is_closed", nullable = false)
    private Boolean is_closed = false;

    @OneToMany(mappedBy = "recruiter")
    private List<OfferModel> offers = new ArrayList<>();

    public boolean isOdc() {
        return company_name != null && ODC_COMPANY_NAME.equalsIgnoreCase(company_name.strip());
    }
}
