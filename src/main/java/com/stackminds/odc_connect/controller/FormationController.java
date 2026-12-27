package com.stackminds.odc_connect.controller;

import com.stackminds.odc_connect.dto.FormationRequestDTO;
import com.stackminds.odc_connect.dto.FormationResponseDTO;
import com.stackminds.odc_connect.security.CurrentUser;
import com.stackminds.odc_connect.service.FormationService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/participants/me/formations")
public class FormationController extends ProfileItemController<FormationRequestDTO, FormationResponseDTO> {

	public FormationController(FormationService service, CurrentUser currentUser) {
		super(service, currentUser);
	}
}
