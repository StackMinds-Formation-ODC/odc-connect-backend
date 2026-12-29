package com.stackminds.odc_connect.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilisateur de la plateforme. Classe abstraite : on manipule un {@link ParticipantModel},
 * un {@link RecruiterModel} ou un {@link AdminModel} (héritage JOINED, une table par classe).
 */
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
@NoArgsConstructor
public abstract class UserModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    @Column(name = "email", nullable = false, length = 254)
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "password_hash", nullable = false)
    private String password_hash;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AccountStatusEnum status = AccountStatusEnum.PENDING;

    /** Mot de passe par défaut encore en place : le compte n'a accès qu'à son changement. */
    @Column(name = "must_change_password", nullable = false)
    private Boolean must_change_password = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime created_at;

    /** Renseignée à la validation du compte par un administrateur (null tant que le compte est PENDING). */
    @Column(name = "validated_at")
    private LocalDateTime validated_at;

    @Column(name = "validation_comment", length = 500)
    private String validation_comment;

    /** Résiliation par le titulaire : le numéro et l'e-mail redeviennent disponibles (null sinon). */
    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    /** Administrateur ayant validé le compte. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validated_by")
    private AdminModel validated_by;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserRoleModel> user_roles = new ArrayList<>();

    public Boolean hasRole(String roleName) {
        return user_roles.stream()
                .anyMatch(ur -> ur.getRole().getName().equalsIgnoreCase(roleName));
    }

    public Boolean can(String permissionCode) {
        return user_roles.stream()
                .anyMatch(ur -> ur.getRole().hasPermission(permissionCode));
    }
}
