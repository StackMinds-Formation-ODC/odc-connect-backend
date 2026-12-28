package com.stackminds.odc_connect.controller;

import com.stackminds.odc_connect.dto.LangageSpokeRequestDTO;
import com.stackminds.odc_connect.dto.LangageSpokeResponseDTO;
import com.stackminds.odc_connect.security.CurrentUser;
import com.stackminds.odc_connect.service.LangageSpokeService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/participants/me/languages")
public class LangageSpokeController extends ProfileItemController<LangageSpokeRequestDTO, LangageSpokeResponseDTO> {

	public LangageSpokeController(LangageSpokeService service, CurrentUser currentUser) {
		super(service, currentUser);
	}
}
