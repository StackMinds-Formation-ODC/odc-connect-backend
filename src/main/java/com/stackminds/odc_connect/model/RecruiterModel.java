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

    @Column(nullable = false, length = 150)
    private String company_name;

    @Column(length = 500)
    private String company_logo;

    @Column(length = 100)
    private String sector;

    @Column(length = 255)
    private String website;

    @Column(nullable = false)
    private Boolean is_approved = false;

    @OneToMany(mappedBy = "recruiter")
    private List<OfferModel> offers = new ArrayList<>();
}
