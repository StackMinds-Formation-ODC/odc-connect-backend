package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.model.ParticipantModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ParticipantRepository extends JpaRepository<ParticipantModel, Long> {

    // Requête explicite : « _ » dans un nom de méthode dérivée serait lu comme une traversée de propriété.
    @Query("select count(p) > 0 from ParticipantModel p where p.odc_registration_number = :number")
    boolean odcRegistrationNumberExists(@Param("number") String number);

    // locate plutôt que like : « % » et « _ » saisis restent du texte ; une recherche vide garde tout.
    @Query("""
            select p from ParticipantModel p
            where locate(lower(:term), lower(concat(p.first_name, ' ', p.last_name))) > 0
               or locate(:term, p.phone) > 0
            """)
    Page<ParticipantModel> search(@Param("term") String term, Pageable pageable);

    long countByStatus(AccountStatusEnum status);
}
