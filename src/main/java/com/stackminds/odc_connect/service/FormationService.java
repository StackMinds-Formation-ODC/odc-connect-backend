package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.FormationRequestDTO;
import com.stackminds.odc_connect.dto.FormationResponseDTO;
import com.stackminds.odc_connect.model.FormationModel;
import com.stackminds.odc_connect.repository.FormationRepository;
import java.util.Comparator;
import org.springframework.stereotype.Service;

@Service
public class FormationService extends ProfileItemService<FormationModel, FormationRequestDTO, FormationResponseDTO> {

	public FormationService(FormationRepository repository, ParticipantService participantService,
			ProfileCompletionService completion) {
		super(repository, participantService, completion);
	}

	@Override
	protected FormationModel newItem() {
		return new FormationModel();
	}

	@Override
	protected void apply(FormationRequestDTO request, FormationModel item) {
		item.setDegree(request.degree());
		item.setSchool(request.school());
		item.setStart_year(request.startYear());
		item.setEnd_year(request.endYear());
		item.setDescription(request.description());
	}

	@Override
	protected FormationResponseDTO toResponse(FormationModel item) {
		return new FormationResponseDTO(item.getId(), item.getDegree(), item.getSchool(), item.getStart_year(),
				item.getEnd_year(), item.getDescription());
	}

	@Override
	protected Comparator<FormationModel> order() {
		return Comparator.comparing(FormationModel::getStart_year).reversed();
	}
}
