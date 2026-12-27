package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.ProjectRequestDTO;
import com.stackminds.odc_connect.dto.ProjectResponseDTO;
import com.stackminds.odc_connect.model.ProjectModel;
import com.stackminds.odc_connect.repository.ProjectRepository;
import org.springframework.stereotype.Service;

@Service
public class ProjectService extends ProfileItemService<ProjectModel, ProjectRequestDTO, ProjectResponseDTO> {

	public ProjectService(ProjectRepository repository, ParticipantService participantService,
			ProfileCompletionService completion) {
		super(repository, participantService, completion);
	}

	@Override
	protected ProjectModel newItem() {
		return new ProjectModel();
	}

	@Override
	protected void apply(ProjectRequestDTO request, ProjectModel item) {
		item.setName(request.name());
		item.setTechnologies(request.technologies());
		item.setDescription(request.description());
		item.setUrl(request.url());
	}

	@Override
	protected ProjectResponseDTO toResponse(ProjectModel item) {
		return new ProjectResponseDTO(item.getId(), item.getName(), item.getTechnologies(), item.getDescription(),
				item.getUrl());
	}
}
