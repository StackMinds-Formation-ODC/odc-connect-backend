package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.ParticipantSkillModel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipantSkillRepository extends JpaRepository<ParticipantSkillModel, Long> {

    List<ParticipantSkillModel> findByParticipantId(Long participantId);

    boolean existsByParticipantIdAndSkillId(Long participantId, Long skillId);
}
