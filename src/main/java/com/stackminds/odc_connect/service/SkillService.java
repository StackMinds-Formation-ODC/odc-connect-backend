package com.stackminds.odc_connect.service;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;
import com.stackminds.odc_connect.dto.PageResponseDTO;
import com.stackminds.odc_connect.dto.SkillRequestDTO;
import com.stackminds.odc_connect.dto.SkillResponseDTO;
import com.stackminds.odc_connect.exception.DuplicateResourceException;
import com.stackminds.odc_connect.exception.ResourceNotFoundException;
import com.stackminds.odc_connect.mapper.SkillMapper;
import com.stackminds.odc_connect.model.SkillModel;
import com.stackminds.odc_connect.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SkillService {

    private final SkillRepository skillRepository;
    private final SkillMapper skillMapper;

    @Transactional
    public SkillResponseDTO createSkill(SkillRequestDTO requestDTO) {
        checkNameAvailable(requestDTO.getName());
        return skillMapper.toResponseDTO(skillRepository.save(skillMapper.toEntity(requestDTO)));
    }

    public PageResponseDTO<SkillResponseDTO> getAllSkills(Pageable pageable) {
        return PageResponseDTO.from(skillRepository.findAll(Paging.sorted(pageable, Sort.by("category", "name")))
                .map(skillMapper::toResponseDTO));
    }

    @Transactional
    public SkillResponseDTO updateSkill(Long id, SkillRequestDTO requestDTO) {
        SkillModel skill = getSkillEntityById(id);
        if (!skill.getName().equals(requestDTO.getName())) {
            checkNameAvailable(requestDTO.getName());
        }
        skillMapper.updateEntity(requestDTO, skill);
        return skillMapper.toResponseDTO(skillRepository.save(skill));
    }

    @Transactional
    public void deleteSkill(Long id) {
        skillRepository.delete(getSkillEntityById(id));
    }

    private void checkNameAvailable(String name) {
        if (skillRepository.existsByName(name)) {
            throw new DuplicateResourceException("Cette compétence existe déjà : " + name);
        }
    }

    public SkillResponseDTO getSkillById(Long id) {
        return skillMapper.toResponseDTO(getSkillEntityById(id));
    }

    public SkillModel getSkillEntityById(Long id) {
        return skillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compétence introuvable avec id=" + id));
    }
}
