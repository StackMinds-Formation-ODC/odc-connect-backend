package com.stackminds.odc_connect.controller;

import com.stackminds.odc_connect.dto.ExperienceRequestDTO;
import com.stackminds.odc_connect.dto.ExperienceResponseDTO;
import com.stackminds.odc_connect.security.CurrentUser;
import com.stackminds.odc_connect.service.ExperienceService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/participants/me/experiences")
public class ExperienceController extends ProfileItemController<ExperienceRequestDTO, ExperienceResponseDTO> {

	public ExperienceController(ExperienceService service, CurrentUser currentUser) {
		super(service, currentUser);
	}
}
