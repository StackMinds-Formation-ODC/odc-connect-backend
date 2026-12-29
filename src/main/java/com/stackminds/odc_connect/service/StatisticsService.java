package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.StatisticsResponseDTO;
import com.stackminds.odc_connect.dto.StatisticsResponseDTO.Companies;
import com.stackminds.odc_connect.dto.StatisticsResponseDTO.Count;
import com.stackminds.odc_connect.dto.StatisticsResponseDTO.Participants;
import com.stackminds.odc_connect.model.ApplicationStatusEnum;
import com.stackminds.odc_connect.model.OfferModel;
import com.stackminds.odc_connect.model.OfferStatusEnum;
import com.stackminds.odc_connect.model.OfferTypeEnum;
import com.stackminds.odc_connect.repository.StatisticsRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Chiffres de suivi de la plateforme : vivier, inscriptions, offres et candidatures. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatisticsService {

	private static final int MONTHS = 12;
	private static final Limit TOP_OFFERS = Limit.of(5);
	private static final List<String> COMPLETION_BANDS = List.of("0-24", "25-49", "50-74", "75-100");

	private final StatisticsRepository repository;

	public StatisticsResponseDTO get() {
		LocalDate today = LocalDate.now();
		YearMonth first = YearMonth.from(today).minusMonths(MONTHS - 1);
		LocalDateTime since = first.atDay(1).atStartOfDay();
		List<OfferModel> offers = repository.offers();
		return new StatisticsResponseDTO(
				new Participants(repository.countVivier(), repository.countRegistered(),
						repository.countEligible(ApplicationService.MIN_COMPLETION), repository.countApplicants(),
						repository.countAcceptedApplicants(), repository.countParticipants(),
						repository.countRevokedParticipants()),
				new Companies(repository.countCompanies(), repository.countActiveCompanies(),
						repository.countRecruitingCompanies(today)),
				repository.countInterviews(),
				applicationsByStatus(),
				byMonth(repository.applicationDates(since), first),
				byMonth(repository.registrationDates(since), first),
				completion(),
				// Une offre publiée dont la date est passée compte comme expirée, comme à l'écran.
				countAll(OfferStatusEnum.values(), offers, offer -> offer.getStatus() == OfferStatusEnum.PUBLISHED
						&& offer.isExpired() ? OfferStatusEnum.EXPIRED : offer.getStatus()),
				countAll(OfferTypeEnum.values(), offers, OfferModel::getType),
				repository.topOffers(TOP_OFFERS),
				// Toutes les compétences : l'écran compare les profils aux offres, critère par critère.
				repository.participantSkills(Limit.unlimited()),
				repository.offerSkills(Limit.unlimited()));
	}

	/** Tous les statuts, dans l'ordre du suivi, y compris ceux à zéro. */
	private List<Count> applicationsByStatus() {
		var found = repository.applicationsByStatus().stream().collect(Collectors.toMap(Count::key, Count::value));
		return Arrays.stream(ApplicationStatusEnum.values())
				.map(status -> new Count(status.name(), found.getOrDefault(status.name(), 0L)))
				.toList();
	}

	private static <E extends Enum<E>> List<Count> countAll(E[] values, List<OfferModel> offers,
			Function<OfferModel, E> key) {
		var found = offers.stream().collect(Collectors.groupingBy(key, Collectors.counting()));
		return Arrays.stream(values)
				.map(value -> new Count(value.name(), found.getOrDefault(value, 0L)))
				.toList();
	}

	private static List<Count> byMonth(List<LocalDateTime> dates, YearMonth first) {
		var found = dates.stream().collect(Collectors.groupingBy(YearMonth::from, Collectors.counting()));
		return IntStream.range(0, MONTHS)
				.mapToObj(first::plusMonths)
				.map(month -> new Count(month.toString(), found.getOrDefault(month, 0L)))
				.toList();
	}

	private List<Count> completion() {
		var found = repository.completionScores().stream()
				.collect(Collectors.groupingBy(score -> Math.min(score / 25, 3), Collectors.counting()));
		return IntStream.range(0, COMPLETION_BANDS.size())
				.mapToObj(band -> new Count(COMPLETION_BANDS.get(band), found.getOrDefault(band, 0L)))
				.toList();
	}
}
