package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.skill.CreateSkillRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.devconnect.DevConnect.service.SkillService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Supporting endpoints so a client can discover/create the skill IDs that are
 * referenced by developer and project requests.
 */
@RestController
@RequestMapping("/api/v1/skills")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    /** GET /api/v1/skills → 200 with a (possibly empty) JSON array. */
    @GetMapping
    public ResponseEntity<List<SkillResponseDTO>> getAllSkills() {
        return ResponseEntity.ok(skillService.getAllSkills());
    }

    /** POST /api/v1/skills → 201 + Location header. */
    @PostMapping
    public ResponseEntity<SkillResponseDTO> createSkill(
            @Valid @RequestBody CreateSkillRequestDTO requestDTO) {

        SkillResponseDTO created = skillService.createSkill(requestDTO);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getSkillId())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }
}
