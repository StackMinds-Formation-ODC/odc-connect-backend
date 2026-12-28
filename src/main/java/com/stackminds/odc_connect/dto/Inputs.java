package com.stackminds.odc_connect.dto;

/** Nettoyage commun des saisies facultatives. */
final class Inputs {

	static final String WEB_URL = "(?i)^https?://\\S+$";

	private Inputs() {
	}

	static String text(String value) {
		return value == null || value.isBlank() ? null : value.strip();
	}

	/** « github.com/nom » est complété ; tout autre schéma que http(s) sera refusé par la validation. */
	static String url(String value) {
		String url = text(value);
		return url == null || url.matches("(?i)^[a-z][a-z0-9+.-]*:.*") ? url : "https://" + url;
	}
}
