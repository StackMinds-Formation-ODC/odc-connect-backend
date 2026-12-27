package com.stackminds.odc_connect.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Classe d'association User - Role : trace qui a attribué le rôle et quand.
 */
@Entity
@Table(
        name = "user_roles",
        uniqueConstraints = @UniqueConstraint(name = "uk_user_roles_user_role", columnNames = {"id_utilisateur", "id_role"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserRoleModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_utilisateur", nullable = false)
    private UserModel user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_role", nullable = false)
    private RoleModel role;

    /** Administrateur ayant attribué le rôle (null pour l'attribution automatique à l'inscription). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "attribue_par")
    private AdminModel assigned_by;

    @CreationTimestamp
    @Column(name = "date_attribution", nullable = false, updatable = false)
    private LocalDateTime assigned_at;
}
