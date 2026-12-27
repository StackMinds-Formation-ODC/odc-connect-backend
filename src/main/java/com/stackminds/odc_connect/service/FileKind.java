package com.stackminds.odc_connect.service;

import java.util.List;

/** Fichiers qu'un participant peut joindre, avec les formats acceptés. */
public enum FileKind {
	PHOTO("photo", List.of("jpg", "png", "webp"), "La photo doit être une image JPG, PNG ou WEBP"),
	CV("cv", List.of("pdf"), "Le CV doit être un fichier PDF");

	final String prefix;
	final List<String> extensions;
	final String refusal;

	FileKind(String prefix, List<String> extensions, String refusal) {
		this.prefix = prefix;
		this.extensions = extensions;
		this.refusal = refusal;
	}
}
