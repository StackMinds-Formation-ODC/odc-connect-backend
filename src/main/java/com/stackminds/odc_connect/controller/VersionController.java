package com.stackminds.odc_connect.controller;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Version du serveur en cours d'exécution, affichée dans la page « À propos ». */
@RestController
@RequestMapping("/api/version")
public class VersionController {

	private final String version;

	VersionController(@Value("${odc.version}") String version) {
		this.version = version;
	}

	@GetMapping
	public Map<String, String> get() {
		return Map.of("version", version);
	}
}
