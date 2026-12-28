package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.model.OfferModel;
import com.stackminds.odc_connect.model.OfferPresenceTypeEnum;
import com.stackminds.odc_connect.model.OfferStatusEnum;
import com.stackminds.odc_connect.model.OfferTypeEnum;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OfferRepository extends JpaRepository<OfferModel, Long>, JpaSpecificationExecutor<OfferModel> {

    Page<OfferModel> findByRecruiterId(Long recruiterId, Pageable pageable);

    List<OfferModel> findByStatusAndDeadlineBefore(OfferStatusEnum status, LocalDate date);

    long countByRecruiterId(Long recruiterId);

    long countByRecruiterIdAndStatus(Long recruiterId, OfferStatusEnum status);

    long countByRecruiterIdAndStatusAndDeadlineGreaterThanEqual(Long recruiterId, OfferStatusEnum status,
            LocalDate date);

    // Offres que voient les participants ; une recherche vide garde tout.
    @Query("""
            select o from OfferModel o
            where o.status = :published and o.deadline >= :today and o.recruiter.status = :active
              and o.type in :types
              and (locate(lower(:term), lower(o.title)) > 0
                or locate(lower(:term), lower(o.recruiter.company_name)) > 0
                or locate(lower(:term), lower(o.description)) > 0
                or locate(lower(:term), lower(coalesce(o.city, ''))) > 0
                or o.presence_type in :presences
                or exists (select s.id from OfferSkillModel s
                           where s.offer = o and locate(lower(:term), lower(s.skill.name)) > 0))
            """)
    Page<OfferModel> searchVisible(@Param("term") String term, @Param("types") Collection<OfferTypeEnum> types,
            @Param("presences") Collection<OfferPresenceTypeEnum> presences,
            @Param("published") OfferStatusEnum published, @Param("active") AccountStatusEnum active,
            @Param("today") LocalDate today, Pageable pageable);
}
