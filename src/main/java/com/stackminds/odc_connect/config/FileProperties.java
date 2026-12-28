package com.stackminds.odc_connect.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** @param directory dossier des fichiers envoyés (photos, CV, affiches d'offre) */
@ConfigurationProperties("odc.files")
public record FileProperties(String directory) {
}
