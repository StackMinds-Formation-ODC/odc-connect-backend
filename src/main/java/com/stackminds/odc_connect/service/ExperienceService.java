package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.ExperienceRequestDTO;
import com.stackminds.odc_connect.dto.ExperienceResponseDTO;
import com.stackminds.odc_connect.model.ExperienceModel;
import com.stackminds.odc_connect.repository.ExperienceRepository;
import java.util.Comparator;
import org.springframework.stereotype.Service;

@Service
public class ExperienceService
		extends ProfileItemService<ExperienceModel, ExperienceRequestDTO, ExperienceResponseDTO> {

	public ExperienceService(ExperienceRepository repository, ParticipantService participantService,
			ProfileCompletionService completion) {
		super(repository, participantService, completion);
	}

	@Override
	protected ExperienceModel newItem() {
		return new ExperienceModel();
	}

	@Override
	protected void apply(ExperienceRequestDTO request, ExperienceModel item) {
		item.setType(request.type());
		item.setTitle(request.title());
		item.setOrganization(request.organization());
		item.setLocation(request.location());
		item.setStart_date(request.startDate());
		item.setEnd_date(request.endDate());
		item.setDescription(request.description());
	}

	@Override
	protected ExperienceResponseDTO toResponse(ExperienceModel item) {
		return new ExperienceResponseDTO(item.getId(), item.getType(), item.getTitle(), item.getOrganization(),
				item.getLocation(), item.getStart_date(), item.getEnd_date(), item.getDescription());
	}

	/** La plus récente d'abord. */
	@Override
	protected Comparator<ExperienceModel> order() {
		return Comparator.comparing(ExperienceModel::getStart_date).reversed();
	}
}
