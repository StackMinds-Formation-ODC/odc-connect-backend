package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.CompanyOfferRequestDTO;
import com.stackminds.odc_connect.dto.OfferResponseDTO;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.OfferMapper;
import com.stackminds.odc_connect.model.OfferModel;
import com.stackminds.odc_connect.model.OfferSkillModel;
import com.stackminds.odc_connect.model.SkillModel;
import com.stackminds.odc_connect.repository.OfferRepository;
import com.stackminds.odc_connect.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Offres de l'entreprise connectée : elle n'atteint que les siennes, et toutes passent par la modération. */
@Service
@RequiredArgsConstructor
@Transactional
public class CompanyOfferService {

	private final OfferService offerService;
	private final OfferRepository offerRepository;
	private final OfferMapper offerMapper;
	private final RecruiterService recruiterService;
	private final SkillRepository skillRepository;

	@Transactional(readOnly = true)
	public List<OfferResponseDTO> list(Long recruiterId) {
		recruiterService.getActiveRecruiter(recruiterId);
		return offerRepository.findByRecruiterId(recruiterId).stream()
				.sorted(Comparator.comparing(OfferModel::getId).reversed())
				.map(offerMapper::toResponseDTO)
				.toList();
	}

	public OfferResponseDTO create(Long recruiterId, CompanyOfferRequestDTO request) {
		recruiterService.getActiveRecruiter(recruiterId);
		OfferModel offer = offerService.getOfferEntityById(offerService.createOffer(recruiterId, request).getId());
		setSkills(offer, request.getSkills());
		return offerMapper.toResponseDTO(offer);
	}

	public OfferResponseDTO update(Long recruiterId, Long offerId, CompanyOfferRequestDTO request) {
		OfferModel offer = own(recruiterId, offerId);
		offerService.updateOffer(offerId, request);
		setSkills(offer, request.getSkills());
		return offerMapper.toResponseDTO(offer);
	}

	public void delete(Long recruiterId, Long offerId) {
		if (!own(recruiterId, offerId).getApplications().isEmpty()) {
			throw new IllegalArgumentException("Cette offre a reçu des candidatures : elle ne peut plus être supprimée");
		}
		offerService.deleteOffer(offerId);
	}

	public OfferResponseDTO replacePoster(Long recruiterId, Long offerId, byte[] content) throws IOException {
		own(recruiterId, offerId);
		return offerService.replacePoster(offerId, content);
	}

	public OfferResponseDTO removePoster(Long recruiterId, Long offerId) {
		own(recruiterId, offerId);
		return offerService.removePoster(offerId);
	}

	@Transactional(readOnly = true)
	public FileStorageService.StoredFile readPoster(Long recruiterId, Long offerId) {
		own(recruiterId, offerId);
		return offerService.readPoster(offerId);
	}

	private OfferModel own(Long recruiterId, Long offerId) {
		recruiterService.getActiveRecruiter(recruiterId);
		OfferModel offer = offerService.getOfferEntityById(offerId);
		if (!offer.getRecruiter().getId().equals(recruiterId)) {
			throw new ResourceNotFoundException("Offre introuvable avec id=" + offerId);
		}
		return offer;
	}

	/** Ajoute et retire la seule différence : tout remplacer heurterait l'unicité (offre, compétence). */
	private void setSkills(OfferModel offer, List<String> names) {
		Map<Long, SkillModel> wanted = new LinkedHashMap<>();
		for (String name : names) {
			SkillModel skill = findOrCreate(name.strip());
			wanted.put(skill.getId(), skill);
		}
		offer.getOffer_skills().removeIf(item -> !wanted.containsKey(item.getSkill().getId()));
		offer.getOffer_skills().forEach(item -> wanted.remove(item.getSkill().getId()));
		wanted.values().forEach(skill ->
				offer.getOffer_skills().add(new OfferSkillModel(null, offer, skill, true, null)));
	}

	private SkillModel findOrCreate(String name) {
		return skillRepository.findFirstByNameIgnoreCase(name)
				.orElseGet(() -> skillRepository.save(new SkillModel(null, name, null)));
	}
}
