package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.config.OtpProperties;
import com.stackminds.odc_connect.exception.InvalidOtpException;
import com.stackminds.odc_connect.exception.OtpThrottledException;
import com.stackminds.odc_connect.exception.PhoneNotInVivierException;
import com.stackminds.odc_connect.exception.PhoneNotVerifiedException;
import com.stackminds.odc_connect.model.OtpModel;
import com.stackminds.odc_connect.repository.OtpRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OtpServiceTest {

	private static final String PHONE = "70112233";

	@Mock
	private OtpRepository repository;
	@Mock
	private VivierService vivierService;
	@Mock
	private UserService userService;
	@Mock
	private SmsSender smsSender;
	@Mock
	private Clock clock;

	private final AtomicReference<OtpModel> stored = new AtomicReference<>();
	private Instant now = Instant.parse("2026-01-01T12:00:00Z");
	private OtpService service;

	@BeforeEach
	void setUp() {
		when(clock.instant()).thenAnswer(call -> now);
		when(repository.findByPhone(PHONE)).thenAnswer(call -> Optional.ofNullable(stored.get()));
		when(repository.save(any())).thenAnswer(call -> {
			stored.set(call.getArgument(0));
			return call.getArgument(0);
		});
		service = new OtpService(repository, vivierService, userService, smsSender,
				new BCryptPasswordEncoder(4), new OtpProperties(true), clock);
	}

	@Test
	void shouldNotSendAnyCodeOutsideVivier() {
		doThrow(new PhoneNotInVivierException("absent")).when(vivierService).check(PHONE);

		assertThatThrownBy(() -> service.send("+226" + PHONE)).isInstanceOf(PhoneNotInVivierException.class);
		verifyNoInteractions(smsSender);
	}

	@Test
	void shouldAcceptCodeJustBeforeTenMinutes() {
		String code = send();
		advance(Duration.ofMinutes(10).minusSeconds(1));

		assertThat(service.verify(PHONE, code)).isNotBlank();
	}

	@Test
	void shouldRejectCodeAfterTenMinutes() {
		String code = send();
		advance(Duration.ofMinutes(10));

		assertThatThrownBy(() -> service.verify(PHONE, code))
				.isInstanceOf(InvalidOtpException.class).hasMessageContaining("expiré");
	}

	@Test
	void shouldUseCodeOnlyOnce() {
		String code = send();
		service.verify(PHONE, code);

		assertThatThrownBy(() -> service.verify(PHONE, code)).isInstanceOf(InvalidOtpException.class);
	}

	@Test
	void shouldLockAfterThreeWrongCodesThenAllowNewCode() {
		String code = send();
		for (int i = 0; i < 2; i++) {
			assertThatThrownBy(() -> service.verify(PHONE, wrong(code))).isInstanceOf(InvalidOtpException.class);
		}
		assertThatThrownBy(() -> service.verify(PHONE, wrong(code))).isInstanceOf(OtpThrottledException.class);
		assertThatThrownBy(() -> service.verify(PHONE, code)).isInstanceOf(OtpThrottledException.class);
		assertThatThrownBy(() -> service.send(PHONE)).isInstanceOf(OtpThrottledException.class);

		advance(Duration.ofMinutes(15));
		assertThat(service.verify(PHONE, send())).isNotBlank();
	}

	@Test
	void shouldKeepAttemptsWhenCodeIsResent() {
		String first = send();
		assertThatThrownBy(() -> service.verify(PHONE, wrong(first))).isInstanceOf(InvalidOtpException.class);
		assertThatThrownBy(() -> service.verify(PHONE, wrong(first))).isInstanceOf(InvalidOtpException.class);
		advance(Duration.ofSeconds(60));
		String second = send();

		assertThatThrownBy(() -> service.verify(PHONE, wrong(second))).isInstanceOf(OtpThrottledException.class);
	}

	@Test
	void shouldWaitOneMinuteBeforeResending() {
		send();
		advance(Duration.ofSeconds(59));

		assertThatThrownBy(() -> service.send(PHONE)).isInstanceOf(OtpThrottledException.class);
	}

	@Test
	void shouldRefuseWrongOrExpiredProof() {
		String token = service.verify(PHONE, send());

		assertThatThrownBy(() -> service.consume(PHONE, "autre")).isInstanceOf(PhoneNotVerifiedException.class);
		advance(Duration.ofMinutes(30));
		assertThatThrownBy(() -> service.consume(PHONE, token)).isInstanceOf(PhoneNotVerifiedException.class);
	}

	private String send() {
		return service.send(PHONE).demoCode();
	}

	private void advance(Duration duration) {
		now = now.plus(duration);
	}

	private static String wrong(String code) {
		return code.equals("000000") ? "111111" : "000000";
	}
}
