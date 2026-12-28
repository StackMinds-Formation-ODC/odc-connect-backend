package com.stackminds.odc_connect.service;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import com.stackminds.odc_connect.config.IkoddiProperties;
import com.stackminds.odc_connect.exception.SmsUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * Envoi par l'API d'IKODDI. Ni le numéro ni le code envoyé ne sont journalisés.
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "odc.sms.provider", havingValue = "ikoddi")
@EnableConfigurationProperties(IkoddiProperties.class)
public class IkoddiSmsSender implements SmsSender {

	// L'envoi a lieu dans la transaction du code : un fournisseur muet ne doit pas la retenir.
	private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
	private static final Duration READ_TIMEOUT = Duration.ofSeconds(10);
	private static final String COUNTRY_NUMBER_CODE = "226";
	private static final String COUNTRY_STRING_CODE = "BF";
	private static final int LOCAL_LENGTH = 8;
	private static final int REASON_LENGTH = 200;

	private final RestClient client;
	private final String groupId;
	private final String sender;

	@Autowired
	public IkoddiSmsSender(IkoddiProperties properties) {
		this(properties, RestClient.builder().requestFactory(requestFactory()));
	}

	IkoddiSmsSender(IkoddiProperties properties, RestClient.Builder builder) {
		this.client = builder.baseUrl(properties.baseUrl())
				.defaultHeader("x-api-key", properties.apiKey())
				.build();
		this.groupId = properties.groupId();
		this.sender = properties.sender();
	}

	@Override
	public void send(String phone, String message) {
		// Mêmes champs que le SDK officiel d'IKODDI
		Map<String, Object> body = Map.of(
				"sentTo", List.of(international(phone)),
				"message", message,
				"from", sender,
				"smsBroadCast", "ODC Connect",
				"countryNumberCode", COUNTRY_NUMBER_CODE,
				"countryStringCode", COUNTRY_STRING_CODE);
		try {
			client.post()
					.uri("/groups/{groupId}/sms", groupId)
					.contentType(MediaType.APPLICATION_JSON)
					.body(body)
					.retrieve()
					.toBodilessEntity();
		} catch (RestClientResponseException e) {
			log.warn("SMS refusé par IKODDI : HTTP {} {}", e.getStatusCode().value(), reason(e));
			throw unavailable();
		} catch (RestClientException e) {
			log.warn("IKODDI injoignable ({})", e.getClass().getSimpleName());
			throw unavailable();
		}
	}

	private static SmsUnavailableException unavailable() {
		return new SmsUnavailableException("Le SMS n'a pas pu être envoyé. Réessayez dans un instant.");
	}

	/** Dit pourquoi (solde, numéro…). La réponse peut citer le numéro : les suites de chiffres sont masquées. */
	private static String reason(RestClientResponseException e) {
		String body = e.getResponseBodyAsString().replaceAll("\\d{4,}", "****").replaceAll("\\s+", " ");
		return body.length() <= REASON_LENGTH ? body : body.substring(0, REASON_LENGTH);
	}

	/** Les numéros sont enregistrés sans indicatif ; IKODDI l'exige, sans « + ». */
	private static String international(String phone) {
		if (phone.length() == LOCAL_LENGTH && !phone.startsWith("+")) {
			return COUNTRY_NUMBER_CODE + phone;
		}
		return phone.replaceFirst("^(\\+|00)", "");
	}

	private static JdkClientHttpRequestFactory requestFactory() {
		var factory = new JdkClientHttpRequestFactory(
				HttpClient.newBuilder().connectTimeout(CONNECT_TIMEOUT).build());
		factory.setReadTimeout(READ_TIMEOUT);
		return factory;
	}
}
