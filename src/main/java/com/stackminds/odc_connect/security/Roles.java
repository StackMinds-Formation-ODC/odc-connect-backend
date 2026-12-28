package com.stackminds.odc_connect.security;

/** Noms des rôles portés par le jeton (claim « roles »). */
public final class Roles {

	public static final String ADMIN = "ADMIN";
	public static final String RECRUITER = "RECRUITER";
	public static final String PARTICIPANT = "PARTICIPANT";

	/** Remplace le rôle tant que le mot de passe par défaut n'a pas été changé. */
	public static final String PASSWORD_CHANGE = "PASSWORD_CHANGE";

	private Roles() {
	}
}
