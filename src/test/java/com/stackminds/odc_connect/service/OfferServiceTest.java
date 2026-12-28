package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.OfferRequestDTO;
import com.stackminds.odc_connect.mapper.OfferMapper;
import com.stackminds.odc_connect.model.AccountStatusEnum;
import com.stackminds.odc_connect.model.OfferModel;
import com.stackminds.odc_connect.model.OfferPresenceTypeEnum;
import com.stackminds.odc_connect.model.OfferTypeEnum;
import com.stackminds.odc_connect.model.RecruiterModel;
import com.stackminds.odc_connect.repository.OfferRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Règle métier : les offres freelance viennent uniquement d'Orange Digital Center. */
@ExtendWith(MockitoExtension.class)
class OfferServiceTest {

	@Mock
	private OfferRepository repository;
	@Mock
	private RecruiterService recruiterService;
	@Mock
	private AdminService adminService;
	@Mock
	private FileStorageService files;

	private OfferService service;

	@BeforeEach
	void setUp() {
		service = new OfferService(repository, new OfferMapper(), recruiterService, adminService, files);
	}

	@Test
	void shouldRejectFreelanceFromAnotherCompany() {
		when(recruiterService.getRecruiterEntityById(1L)).thenReturn(recruiter("Tech Burkina"));

		assertThatThrownBy(() -> service.createOffer(1L, request(OfferTypeEnum.FREELANCE)))
				.hasMessageContaining("Orange Digital Center");
		verify(repository, never()).save(any());
	}

	@Test
	void shouldAcceptFreelanceFromOdc() {
		when(recruiterService.getRecruiterEntityById(1L)).thenReturn(recruiter("Orange Digital Center"));
		when(repository.save(any())).thenAnswer(call -> call.getArgument(0));

		assertThat(service.createOffer(1L, request(OfferTypeEnum.FREELANCE)).getType())
				.isEqualTo(OfferTypeEnum.FREELANCE);
	}

	@Test
	void shouldNotTurnAnotherCompanyOfferIntoFreelance() {
		OfferModel offer = new OfferModel();
		offer.setRecruiter(recruiter("Tech Burkina"));
		offer.setType(OfferTypeEnum.CDD);
		when(repository.findById(2L)).thenReturn(Optional.of(offer));

		assertThatThrownBy(() -> service.updateOffer(2L, request(OfferTypeEnum.FREELANCE)))
				.isInstanceOf(IllegalArgumentException.class);
		assertThat(offer.getType()).isEqualTo(OfferTypeEnum.CDD);
	}

	private static RecruiterModel recruiter(String company) {
		RecruiterModel recruiter = new RecruiterModel();
		recruiter.setCompany_name(company);
		recruiter.setStatus(AccountStatusEnum.APPROVED);
		return recruiter;
	}

	private static OfferRequestDTO request(OfferTypeEnum type) {
		return new OfferRequestDTO("Développeur mobile", "Poste", type, OfferPresenceTypeEnum.IN_PERSON,
				"Ouagadougou", LocalDate.of(2099, 1, 1));
	}
}
