package com.stackminds.odc_connect.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Rôle RBAC (ex. PARTICIPANT, RECRUITER, ADMIN) regroupant un ensemble de permissions.
 */
@Entity
@Table(name = "roles")
@Getter
@Setter
@NoArgsConstructor
public class RoleModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 50)
    private String name;

    @Column(length = 255)
    private String description;

    @OneToMany(mappedBy = "role", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RolePermissionModel> role_permissions = new ArrayList<>();

    /** Vrai si l'une des permissions du rôle porte ce code. */
    public Boolean hasPermission(String code) {
        return role_permissions.stream()
                .anyMatch(rp -> rp.getPermission().getCode().equals(code));
    }
}
