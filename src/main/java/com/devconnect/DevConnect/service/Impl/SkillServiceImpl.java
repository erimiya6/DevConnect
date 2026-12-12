package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.skill.CreateSkillRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;

    public SkillServiceImpl(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkillResponseDTO> getAllSkills() {
        return skillRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public SkillResponseDTO createSkill(CreateSkillRequestDTO requestDTO) {
        String name = requestDTO.getName().trim();
        String category = requestDTO.getCategory().trim();

        if (skillRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("A skill named '" + name + "' already exists");
        }

        Skill skill = new Skill(name, category);
        Skill saved = skillRepository.saveAndFlush(skill);
        return toResponseDTO(saved);
    }

    private SkillResponseDTO toResponseDTO(Skill skill) {
        return new SkillResponseDTO(skill.getSkillId(), skill.getName(), skill.getCategory());
    }
}
