package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.ParticipantSkillModel;

public interface ParticipantSkillRepository extends ProfileItemRepository<ParticipantSkillModel> {

    boolean existsByParticipantIdAndSkillId(Long participantId, Long skillId);
}
