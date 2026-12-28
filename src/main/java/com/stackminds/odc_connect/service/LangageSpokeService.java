package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.LangageSpokeRequestDTO;
import com.stackminds.odc_connect.dto.LangageSpokeResponseDTO;
import com.stackminds.odc_connect.model.LangageSpokeModel;
import com.stackminds.odc_connect.repository.LangageSpokeRepository;
import org.springframework.stereotype.Service;

@Service
public class LangageSpokeService
		extends ProfileItemService<LangageSpokeModel, LangageSpokeRequestDTO, LangageSpokeResponseDTO> {

	public LangageSpokeService(LangageSpokeRepository repository, ParticipantService participantService,
			ProfileCompletionService completion) {
		super(repository, participantService, completion);
	}

	@Override
	protected LangageSpokeModel newItem() {
		return new LangageSpokeModel();
	}

	@Override
	protected void apply(LangageSpokeRequestDTO request, LangageSpokeModel item) {
		item.setName(request.name().strip());
		item.setLevel(request.level());
	}

	@Override
	protected LangageSpokeResponseDTO toResponse(LangageSpokeModel item) {
		return new LangageSpokeResponseDTO(item.getId(), item.getName(), item.getLevel());
	}
}
