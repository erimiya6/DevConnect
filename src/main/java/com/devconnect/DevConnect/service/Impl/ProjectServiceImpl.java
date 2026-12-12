package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAllByOrderByProjectIdAsc()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        Project project = findProject(projectId);
        return toResponseDTO(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        String normalizedSkill = requireSkill(skill);
        return projectRepository.findProjectsBySkill(normalizedSkill)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException(
                    "Developer with id " + developerId + " was not found");
        }

        return projectRepository.findProjectsByDeveloperId(developerId)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO requestDTO) {
        Developer owner = developerRepository.findById(requestDTO.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer with id " + requestDTO.getOwnerId() + " was not found"));

        Project project = new Project();
        project.setTitle(requestDTO.getTitle().trim());
        project.setDescription(requestDTO.getDescription().trim());
        project.setStatus(requestDTO.getStatus());
        project.setOwner(owner);
        project.setSkills(resolveSkills(requestDTO.getSkillIds()));

        Project saved = projectRepository.saveAndFlush(project);
        return toResponseDTO(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId,
                                             UpdateProjectRequestDTO requestDTO) {
        Project project = findProject(projectId);

        project.setTitle(requestDTO.getTitle().trim());
        project.setDescription(requestDTO.getDescription().trim());
        project.setStatus(requestDTO.getStatus());
        // PUT replaces the whole resource: an omitted skillIds clears skills.
        project.setSkills(resolveSkills(requestDTO.getSkillIds()));

        Project saved = projectRepository.saveAndFlush(project);
        return toResponseDTO(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId,
                                            PatchProjectRequestDTO requestDTO) {
        Project project = findProject(projectId);

        if (requestDTO.isTitleProvided()) {
            if (requestDTO.getTitle() == null || requestDTO.getTitle().isBlank()) {
                throw new IllegalArgumentException(
                        "title must not be null or blank in a PATCH request");
            }
            project.setTitle(requestDTO.getTitle().trim());
        }

        if (requestDTO.isDescriptionProvided()) {
            if (requestDTO.getDescription() == null || requestDTO.getDescription().isBlank()) {
                throw new IllegalArgumentException(
                        "description must not be null or blank in a PATCH request");
            }
            project.setDescription(requestDTO.getDescription().trim());
        }

        if (requestDTO.isStatusProvided()) {
            if (requestDTO.getStatus() == null) {
                throw new IllegalArgumentException(
                        "status must not be null in a PATCH request");
            }
            project.setStatus(requestDTO.getStatus());
        }

        if (requestDTO.isSkillIdsProvided()) {
            // Explicit null or [] both clear the required-skills list.
            project.setSkills(resolveSkills(requestDTO.getSkillIds()));
        }

        Project saved = projectRepository.saveAndFlush(project);
        return toResponseDTO(saved);
    }

    // ─── Helpers ─────────────────────────────────────────────────

    private Project findProject(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Project with id " + projectId + " was not found"));
    }

    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Long> uniqueIds = new LinkedHashSet<>(skillIds);
        if (uniqueIds.contains(null)) {
            throw new IllegalArgumentException("skillIds must not contain null");
        }
        if (uniqueIds.stream().anyMatch(id -> id <= 0)) {
            throw new IllegalArgumentException("skillIds must contain positive numbers only");
        }

        List<Skill> skills = new ArrayList<>(skillRepository.findAllById(uniqueIds));
        if (skills.size() != uniqueIds.size()) {
            Set<Long> foundIds = skills.stream()
                    .map(Skill::getSkillId)
                    .collect(Collectors.toSet());
            List<Long> missingIds = uniqueIds.stream()
                    .filter(id -> !foundIds.contains(id))
                    .toList();
            throw new IllegalArgumentException("Unknown skill id(s): " + missingIds);
        }

        skills.sort(Comparator.comparing(Skill::getSkillId));
        return skills;
    }

    private String requireSkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new IllegalArgumentException("Query parameter 'skill' must not be blank");
        }
        return skill.trim();
    }

    private ProjectResponseDTO toResponseDTO(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.setProjectId(project.getProjectId());
        dto.setTitle(project.getTitle());
        dto.setDescription(project.getDescription());
        dto.setStatus(project.getStatus());
        dto.setOwner(toDeveloperSummary(project.getOwner()));
        dto.setCreatedAt(project.getCreatedAt());
        dto.setUpdatedAt(project.getUpdatedAt());

        List<ProjectMember> members = project.getMembers() == null
                ? List.of()
                : project.getMembers();
        dto.setMembers(members.stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(ProjectMember::getId))
                .map(this::toMemberResponseDTO)
                .toList());

        List<Skill> skills = project.getSkills() == null ? List.of() : project.getSkills();
        dto.setSkills(skills.stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(Skill::getSkillId))
                .map(this::toSkillResponseDTO)
                .toList());

        return dto;
    }

    private ProjectMemberResponseDTO toMemberResponseDTO(ProjectMember member) {
        ProjectMemberResponseDTO dto = new ProjectMemberResponseDTO();
        dto.setProjectMemberId(member.getId());
        dto.setDeveloper(toDeveloperSummary(member.getDeveloper()));
        dto.setMemberRole(member.getMemberRole());
        dto.setJoinedAt(member.getJoinedAt());
        return dto;
    }

    private DeveloperSummaryDTO toDeveloperSummary(Developer developer) {
        if (developer == null) {
            return null;
        }
        return new DeveloperSummaryDTO(developer.getDeveloperId(), developer.getName());
    }

    private SkillResponseDTO toSkillResponseDTO(Skill skill) {
        return new SkillResponseDTO(skill.getSkillId(), skill.getName(), skill.getCategory());
    }
}
