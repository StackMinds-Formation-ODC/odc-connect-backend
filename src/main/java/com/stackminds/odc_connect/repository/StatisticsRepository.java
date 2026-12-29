package com.stackminds.odc_connect.repository;

import com.stackminds.odc_connect.dto.StatisticsResponseDTO.Count;
import com.stackminds.odc_connect.dto.StatisticsResponseDTO.TopOffer;
import com.stackminds.odc_connect.model.OfferModel;
import com.stackminds.odc_connect.model.UserModel;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

/** Requêtes de comptage de la page « Statistiques » ; lecture seule. */
public interface StatisticsRepository extends Repository<UserModel, Long> {

	@Query("select count(v) from VivierModel v")
	long countVivier();

	@Query("select count(p) from ParticipantModel p")
	long countParticipants();

	@Query("select count(p) from ParticipantModel p where p.status <> 'APPROVED'")
	long countRevokedParticipants();

	@Query("select count(p) from ParticipantModel p where p.vivier is not null")
	long countRegistered();

	@Query("select count(p) from ParticipantModel p where p.vivier is not null and p.completion_score >= :minimum")
	long countEligible(int minimum);

	@Query("select count(distinct a.participant.id) from ApplicationModel a where a.participant.vivier is not null")
	long countApplicants();

	@Query("select count(distinct a.participant.id) from ApplicationModel a "
			+ "where a.participant.vivier is not null and a.status = 'APPROVED'")
	long countAcceptedApplicants();

	@Query("select p.completion_score from ParticipantModel p")
	List<Integer> completionScores();

	@Query("select p.created_at from ParticipantModel p where p.created_at >= :since")
	List<LocalDateTime> registrationDates(LocalDateTime since);

	@Query("select a.applied_at from ApplicationModel a where a.applied_at >= :since")
	List<LocalDateTime> applicationDates(LocalDateTime since);

	@Query("select new com.stackminds.odc_connect.dto.StatisticsResponseDTO$Count(cast(a.status as string), count(a)) "
			+ "from ApplicationModel a group by a.status")
	List<Count> applicationsByStatus();

	@Query("select count(a) from ApplicationModel a where a.interview_at is not null")
	long countInterviews();

	@Query("select new com.stackminds.odc_connect.dto.StatisticsResponseDTO$TopOffer(o.title, r.company_name, "
			+ "count(a)) from ApplicationModel a join a.offer o join o.recruiter r "
			+ "group by o.id, o.title, r.company_name order by count(a) desc, o.id desc")
	List<TopOffer> topOffers(Limit limit);

	@Query("select o from OfferModel o")
	List<OfferModel> offers();

	@Query("select count(r) from RecruiterModel r")
	long countCompanies();

	@Query("select count(r) from RecruiterModel r where r.status = 'APPROVED'")
	long countActiveCompanies();

	@Query("select count(distinct o.recruiter.id) from OfferModel o "
			+ "where o.status = 'PUBLISHED' and o.deadline >= :today and o.recruiter.status = 'APPROVED'")
	long countRecruitingCompanies(LocalDate today);

	@Query("select new com.stackminds.odc_connect.dto.StatisticsResponseDTO$Count(s.name, count(ps)) "
			+ "from ParticipantSkillModel ps join ps.skill s group by s.name order by count(ps) desc, s.name")
	List<Count> participantSkills(Limit limit);

	@Query("select new com.stackminds.odc_connect.dto.StatisticsResponseDTO$Count(s.name, count(os)) "
			+ "from OfferSkillModel os join os.skill s group by s.name order by count(os) desc, s.name")
	List<Count> offerSkills(Limit limit);
}
