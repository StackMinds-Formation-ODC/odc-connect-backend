package com.stackminds.odc_connect.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Classe d'association Role - Permission : date d'octroi de la permission au rôle.
 */
@Entity
@Table(
        name = "role_permissions",
        uniqueConstraints = @UniqueConstraint(name = "uk_role_permissions_role_permission", columnNames = {"id_role", "id_permission"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RolePermissionModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_role", nullable = false)
    private RoleModel role;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_permission", nullable = false)
    private PermissionModel permission;

    @CreationTimestamp
    @Column(name = "date_attribution", nullable = false, updatable = false)
    private LocalDateTime granted_at;
}
