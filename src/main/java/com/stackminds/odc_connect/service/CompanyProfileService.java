package com.stackminds.odc_connect.service;

import com.stackminds.odc_connect.dto.CompanyProfileRequestDTO;
import com.stackminds.odc_connect.dto.RecruiterResponseDTO;
import com.stackminds.odc_connect.mapper.RecruiterMapper;
import com.stackminds.odc_connect.model.RecruiterModel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Modification du profil par l'entreprise connectée. */
@Service
@RequiredArgsConstructor
@Transactional
public class CompanyProfileService {

	private final RecruiterService recruiterService;
	private final RecruiterMapper recruiterMapper;
	private final UserService userService;
	private final FileStorageService files;

	public RecruiterResponseDTO update(Long recruiterId, CompanyProfileRequestDTO request) {
		RecruiterModel recruiter = recruiterService.getActiveRecruiter(recruiterId);
		if (!recruiter.getEmail().equalsIgnoreCase(request.email())) {
			userService.checkEmailAvailable(request.email());
		}
		if (!recruiter.getPhone().equals(request.phone())) {
			userService.checkPhoneAvailable(request.phone());
		}
		recruiter.setEmail(request.email());
		recruiter.setPhone(request.phone());
		recruiter.setSector(request.sector());
		recruiter.setWebsite(request.website());
		return recruiterMapper.toResponseDTO(recruiter);
	}

	public RecruiterResponseDTO replaceLogo(Long recruiterId, byte[] content) {
		RecruiterModel recruiter = recruiterService.getActiveRecruiter(recruiterId);
		files.deleteAfterCommit(recruiter.getCompany_logo());
		recruiter.setCompany_logo(files.store(FileKind.LOGO, content));
		return recruiterMapper.toResponseDTO(recruiter);
	}

	public RecruiterResponseDTO removeLogo(Long recruiterId) {
		RecruiterModel recruiter = recruiterService.getActiveRecruiter(recruiterId);
		files.deleteAfterCommit(recruiter.getCompany_logo());
		recruiter.setCompany_logo(null);
		return recruiterMapper.toResponseDTO(recruiter);
	}

	@Transactional(readOnly = true)
	public FileStorageService.StoredFile readLogo(Long recruiterId) {
		return files.load(recruiterService.getActiveRecruiter(recruiterId).getCompany_logo());
	}
}
