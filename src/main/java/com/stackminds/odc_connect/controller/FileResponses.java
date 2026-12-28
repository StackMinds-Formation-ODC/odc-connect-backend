package com.stackminds.odc_connect.controller;

import com.stackminds.odc_connect.service.FileStorageService.StoredFile;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/** Réponse portant un fichier enregistré. */
final class FileResponses {

	private FileResponses() {
	}

	static ResponseEntity<byte[]> of(StoredFile file) {
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType(file.contentType()))
				.body(file.content());
	}
}
