package com.stackminds.odc_connect.service;

/** Envoi de SMS. Fournisseur choisi par {@code odc.sms.provider} : {@code local} (défaut) ou {@code ikoddi}. */
public interface SmsSender {

	void send(String phone, String message);
}
