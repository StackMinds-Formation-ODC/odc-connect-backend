package com.stackminds.odc_connect.service;

/** Envoi de SMS. À implémenter avec le fournisseur retenu pour la production. */
public interface SmsSender {

	void send(String phone, String message);
}
