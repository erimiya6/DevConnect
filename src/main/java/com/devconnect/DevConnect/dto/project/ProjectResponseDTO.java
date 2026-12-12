package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Response body for project endpoints.
 * Every relationship is represented by a bounded summary DTO or by IDs, never
 * by a raw JPA entity.
 */
public class ProjectResponseDTO {

    private Long projectId;
    private String title;
    private String description;
    private ProjectStatus status;
    private DeveloperSummaryDTO owner;
    private List<ProjectMemberResponseDTO> members = new ArrayList<>();
    private List<SkillResponseDTO> skills = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProjectResponseDTO() {
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public DeveloperSummaryDTO getOwner() {
        return owner;
    }

    public void setOwner(DeveloperSummaryDTO owner) {
        this.owner = owner;
    }

    public List<ProjectMemberResponseDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberResponseDTO> members) {
        this.members = members;
    }

    public List<SkillResponseDTO> getSkills() {
        return skills;
    }

    public void setSkills(List<SkillResponseDTO> skills) {
        this.skills = skills;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
