package com.stackminds.odc_connect.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Administrateur de la plateforme (validation des comptes, modération des offres, KPI).
 * Les actions (approveUser, moderateOffer, getKpiReport) relèvent de la couche service.
 */
@Entity
@Table(name = "admins")
@PrimaryKeyJoinColumn(name = "id")
@Getter
@Setter
@NoArgsConstructor
public class AdminModel extends UserModel {

    @Column(name = "first_name", length = 100)
    private String first_name;

    @Column(name = "last_name", length = 100)
    private String last_name;
}
