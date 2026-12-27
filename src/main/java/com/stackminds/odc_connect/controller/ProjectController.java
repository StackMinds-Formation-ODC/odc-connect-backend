package com.stackminds.odc_connect.controller;

import com.stackminds.odc_connect.dto.ProjectRequestDTO;
import com.stackminds.odc_connect.dto.ProjectResponseDTO;
import com.stackminds.odc_connect.security.CurrentUser;
import com.stackminds.odc_connect.service.ProjectService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/participants/me/projects")
public class ProjectController extends ProfileItemController<ProjectRequestDTO, ProjectResponseDTO> {

	public ProjectController(ProjectService service, CurrentUser currentUser) {
		super(service, currentUser);
	}
}
