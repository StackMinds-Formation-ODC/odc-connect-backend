package com.stackminds.odc_connect.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** @param directory dossier des photos et CV envoyés par les participants */
@ConfigurationProperties("odc.files")
public record FileProperties(String directory) {
}
