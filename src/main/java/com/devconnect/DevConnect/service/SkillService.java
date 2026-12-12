package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.skill.CreateSkillRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;

import java.util.List;

/**
 * Supporting skill operations. Skills must exist before they can be attached
 * to a developer or a project by ID.
 */
public interface SkillService {

    List<SkillResponseDTO> getAllSkills();

    SkillResponseDTO createSkill(CreateSkillRequestDTO requestDTO);
}
