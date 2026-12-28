package com.stackminds.odc_connect.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.stackminds.odc_connect.config.IkoddiProperties;
import com.stackminds.odc_connect.exception.SmsUnavailableException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

@ExtendWith(OutputCaptureExtension.class)
class IkoddiSmsSenderTest {

	private static final String URL = "https://sms.example.invalid/api/v1/groups/42/sms";

	private final RestClient.Builder builder = RestClient.builder();
	private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
	private final IkoddiSmsSender sender = new IkoddiSmsSender(
			new IkoddiProperties("test-key", "42", "Ikoddi", "https://sms.example.invalid/api/v1"), builder);

	@Test
	void shouldSendTheNumberWithItsCountryCodeAndNoPlus() {
		server.expect(requestTo(URL))
				.andExpect(header("x-api-key", "test-key"))
				.andExpect(content().json("""
						{"sentTo": ["22670000000"], "message": "Bonjour", "from": "Ikoddi",
						 "countryNumberCode": "226", "countryStringCode": "BF"}"""))
				.andRespond(withSuccess());

		sender.send("70000000", "Bonjour");

		server.verify();
	}

	@Test
	void shouldReportSmsUnavailableWhenTheProviderRefuses() {
		server.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.UNAUTHORIZED));

		assertThatThrownBy(() -> sender.send("70000000", "Bonjour")).isInstanceOf(SmsUnavailableException.class);
	}

	@Test
	void shouldLogTheRefusalReasonWithoutThePhoneNumber(CapturedOutput output) {
		server.expect(requestTo(URL))
				.andRespond(withStatus(HttpStatus.BAD_REQUEST)
						.contentType(MediaType.APPLICATION_JSON)
						.body("""
								{"message": "Solde insuffisant pour 22670000000"}"""));

		assertThatThrownBy(() -> sender.send("70000000", "Bonjour")).isInstanceOf(SmsUnavailableException.class);

		assertThat(output).contains("HTTP 400", "insuffisant").doesNotContain("70000000");
	}
}
