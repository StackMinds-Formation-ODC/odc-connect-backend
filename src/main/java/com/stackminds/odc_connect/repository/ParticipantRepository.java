package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.model.ParticipantModel;
import com.stackminds.odc_connect.model.VivierModel;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ParticipantRepository extends JpaRepository<ParticipantModel, Long> {

    // locate plutôt que like : « % » et « _ » saisis restent du texte ; une recherche vide garde tout.
    @Query("""
            select p from ParticipantModel p
            where locate(lower(:term), lower(concat(p.first_name, ' ', p.last_name))) > 0
               or locate(:term, p.phone) > 0
            """)
    Page<ParticipantModel> search(@Param("term") String term, Pageable pageable);

    long countByStatus(AccountStatusEnum status);

    Optional<ParticipantModel> findByVivier(VivierModel vivier);
}
