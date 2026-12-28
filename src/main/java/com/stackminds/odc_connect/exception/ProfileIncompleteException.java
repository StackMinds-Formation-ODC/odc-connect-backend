package com.stackminds.odc_connect.exception;

/** Profil trop peu rempli pour postuler (403). */
public class ProfileIncompleteException extends RuntimeException {

	public ProfileIncompleteException(String message) {
		super(message);
	}
}
