package com.stackminds.odc_connect.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Utilisateur authentifié par le jeton. */
@Component
public class CurrentUser {

	/** Identifiant de l'utilisateur (claim « sub »). */
	public Long id() {
		return Long.valueOf(SecurityContextHolder.getContext().getAuthentication().getName());
	}
}
