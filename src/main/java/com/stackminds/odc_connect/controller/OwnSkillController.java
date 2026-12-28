package com.stackminds.odc_connect.controller;

import com.stackminds.odc_connect.dto.OwnSkillRequestDTO;
import com.stackminds.odc_connect.dto.OwnSkillResponseDTO;
import com.stackminds.odc_connect.security.CurrentUser;
import com.stackminds.odc_connect.service.OwnSkillService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/participants/me/skills")
public class OwnSkillController extends ProfileItemController<OwnSkillRequestDTO, OwnSkillResponseDTO> {

	public OwnSkillController(OwnSkillService service, CurrentUser currentUser) {
		super(service, currentUser);
	}
}
