package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.model.OfferModel;
import com.stackminds.odc_connect.model.OfferStatusEnum;
import com.stackminds.odc_connect.repository.OfferRepository;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Retire les offres dont la date limite est passée. */
@Service
@RequiredArgsConstructor
public class OfferExpiryService {

    private final OfferRepository offerRepository;

    /** Chaque nuit à minuit, et au démarrage pour rattraper les nuits où l'application était arrêtée. */
    @Scheduled(cron = "0 0 0 * * *")
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void expireOverdueOffers() {
        offerRepository.findByStatusAndDeadlineBefore(OfferStatusEnum.PUBLISHED, LocalDate.now())
                .forEach(OfferModel::expireAtMidnight);
    }
}
