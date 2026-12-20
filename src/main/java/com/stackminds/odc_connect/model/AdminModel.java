package com.stackminds.odc_connect.model;

import jakarta.persistence.*;
import lombok.NoArgsConstructor;

/**
 * Administrateur de la plateforme (validation des comptes, modération des offres, KPI).
 * Pas d'attribut propre : les actions (approveUser, moderateOffer, getKpiReport) relèvent de la couche service.
 */
@Entity
@Table(name = "admins")
@PrimaryKeyJoinColumn(name = "id")
@NoArgsConstructor
public class AdminModel extends UserModel {
}
