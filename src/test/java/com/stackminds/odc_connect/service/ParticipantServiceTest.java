package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.ParticipantRequestDTO;
import com.stackminds.odc_connect.dto.ParticipantResponseDTO;
import com.stackminds.odc_connect.dto.ParticipantSkillRequestDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.mapper.ParticipantMapper;
import com.stackminds.odc_connect.model.ParticipantModel;
import com.stackminds.odc_connect.model.SkillModel;
import com.stackminds.odc_connect.repository.ParticipantRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParticipantServiceTest {

	@Mock ParticipantRepository participantRepository;
	@Mock UserService userService;
	@Mock SkillService skillService;
	@Mock PasswordEncoder passwordEncoder;
	@Spy ParticipantMapper participantMapper = new ParticipantMapper();
	@InjectMocks ParticipantService service;

	private final ParticipantModel participant = new ParticipantModel("ODC-001", "Awa", "Traore");

	@Test
	void shouldAddSkillAndUpdateCompletionScore() {
		givenParticipantAndSkill(10L);
		when(participantRepository.saveAndFlush(participant)).thenReturn(participant);

		ParticipantResponseDTO response = service.saveSkill(1L, 10L, new ParticipantSkillRequestDTO(3, 2));

		assertThat(response.getSkills()).hasSize(1);
		assertThat(response.getSkills().getFirst().getLevel()).isEqualTo(3);
		assertThat(response.getCompletionScore()).isEqualTo(60); // prénom + nom + une compétence = 3 critères sur 5
	}

	@Test
	void shouldUpdateExistingSkillInsteadOfDuplicatingIt() {
		givenParticipantAndSkill(10L);
		when(participantRepository.saveAndFlush(participant)).thenReturn(participant);

		service.saveSkill(1L, 10L, new ParticipantSkillRequestDTO(2, 1));
		ParticipantResponseDTO response = service.saveSkill(1L, 10L, new ParticipantSkillRequestDTO(5, 4));

		assertThat(response.getSkills()).hasSize(1);
		assertThat(response.getSkills().getFirst().getLevel()).isEqualTo(5);
		assertThat(response.getSkills().getFirst().getYearsExperience()).isEqualTo(4);
	}

	@Test
	void shouldRejectSixteenthSkill() {
		for (long i = 1; i <= ParticipantService.MAX_SKILLS; i++) {
			participant.addSkill(skill(i), 1, 0);
		}
		givenParticipantAndSkill(99L);

		assertThatThrownBy(() -> service.saveSkill(1L, 99L, new ParticipantSkillRequestDTO(1, 0)))
				.isInstanceOf(IllegalArgumentException.class);
		verify(participantRepository, never()).saveAndFlush(any());
	}

	@Test
	void shouldRejectDuplicateMatricule() {
		when(participantRepository.existsByMatriculeOdc("ODC-001")).thenReturn(true);
		ParticipantRequestDTO request = new ParticipantRequestDTO(
				"+22670000001", "awa@example.invalid", "motdepasse", "ODC-001", "Awa", "Traore", null, null);

		assertThatThrownBy(() -> service.createParticipant(request))
				.isInstanceOf(DuplicateResourceException.class);
		verify(participantRepository, never()).save(any());
	}

	private void givenParticipantAndSkill(long skillId) {
		when(participantRepository.findById(1L)).thenReturn(Optional.of(participant));
		when(skillService.getSkillEntityById(skillId)).thenReturn(skill(skillId));
	}

	private static SkillModel skill(long id) {
		SkillModel skill = new SkillModel("Compétence " + id, null);
		ReflectionTestUtils.setField(skill, "id", id);
		return skill;
	}
}
