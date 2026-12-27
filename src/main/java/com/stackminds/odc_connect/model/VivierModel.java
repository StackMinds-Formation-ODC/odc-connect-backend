package com.stackminds.odc_connect.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Numéro de téléphone connu d'ODC, relié à un participant au plus. */
@Entity
@Table(name = "vivier")
@Getter
@Setter
@NoArgsConstructor
public class VivierModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Numéro local à 8 chiffres, sans indicatif. */
    @Column(name = "telephone", nullable = false, unique = true, length = 20)
    private String phone;
}
