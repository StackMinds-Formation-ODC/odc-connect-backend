package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.exception.PhoneNotInVivierException;
import com.stackminds.odc_connect.model.ParticipantModel;
import com.stackminds.odc_connect.model.VivierModel;
import com.stackminds.odc_connect.repository.VivierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Seul un numéro du vivier peut être celui d'un participant. */
@Service
@RequiredArgsConstructor
public class VivierService {

    private final VivierRepository vivierRepository;

    /** Refuse le numéro s'il n'est pas dans le vivier. */
    @Transactional(readOnly = true)
    public void check(String phone) {
        find(phone);
    }

    /** Relie le participant à l'entrée de son numéro, ou refuse si elle n'existe pas. */
    @Transactional
    public void link(ParticipantModel participant) {
        participant.setVivier(find(participant.getPhone()));
    }

    private VivierModel find(String phone) {
        return vivierRepository.findByPhone(phone)
                .orElseThrow(() -> new PhoneNotInVivierException(
                        "Ce numéro ne figure pas dans le vivier ODC : " + phone));
    }
}
