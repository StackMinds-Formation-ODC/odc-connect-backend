package com.stackminds.odc_connect.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import com.stackminds.odc_connect.model.ApplicationModel;
import com.stackminds.odc_connect.model.ApplicationStatusEnum;
import com.stackminds.odc_connect.model.OfferModel;
import org.junit.jupiter.api.Test;

/** Une candidature s'annule jusqu'à la date limite de l'offre comprise, sauf après un refus. */
class ApplicationCancellationTest {

	@Test
	void shouldBeCancellableUntilTheOfferDeadlineIncluded() {
		assertThat(application(LocalDate.now(), ApplicationStatusEnum.APPROVED).isCancellable()).isTrue();
		assertThat(application(LocalDate.now().minusDays(1), ApplicationStatusEnum.SENT).isCancellable()).isFalse();
		assertThat(application(LocalDate.now().plusDays(1), ApplicationStatusEnum.REJECTED).isCancellable()).isFalse();
	}

	private static ApplicationModel application(LocalDate deadline, ApplicationStatusEnum status) {
		OfferModel offer = new OfferModel();
		offer.setDeadline(deadline);
		ApplicationModel application = new ApplicationModel();
		application.setOffer(offer);
		application.setStatus(status);
		return application;
	}
}
