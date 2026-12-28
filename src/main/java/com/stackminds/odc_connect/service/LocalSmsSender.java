package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.exception.SmsUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Aucun fournisseur SMS n'est branché : journalise le message en développement, refuse sinon
 * (le code ne doit jamais apparaître dans les journaux de production).
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "odc.sms.provider", havingValue = "local", matchIfMissing = true)
public class LocalSmsSender implements SmsSender {

	private final boolean logMessages;

	public LocalSmsSender(@Value("${odc.sms.log-messages:false}") boolean logMessages) {
		this.logMessages = logMessages;
	}

	@Override
	public void send(String phone, String message) {
		if (!logMessages) {
			throw new SmsUnavailableException("L'envoi de SMS n'est pas encore disponible. Veuillez contacter ODC.");
		}
		log.info("SMS (simulé) pour {} : {}", phone, message);
	}
}
