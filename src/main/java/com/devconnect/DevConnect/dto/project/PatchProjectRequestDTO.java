package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request body for PATCH /api/v1/projects/{id}.
 *
 * Same semantics as the developer PATCH DTO:
 *   - Omitted field         → unchanged.
 *   - Explicit null         → 400 for required fields (title, description,
 *                             status); clears skillIds for the optional list.
 *   - skillIds: []          → clears all required skills.
 *
 * The owner cannot be changed through PATCH.
 */
public class PatchProjectRequestDTO {

    @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
    private String title;

    @Size(max = 4000, message = "Description must not exceed 4000 characters")
    private String description;

    private ProjectStatus status;

    private List<@Positive(message = "Skill id must be a positive number") Long> skillIds;

    private boolean titleProvided;
    private boolean descriptionProvided;
    private boolean statusProvided;
    private boolean skillIdsProvided;

    public PatchProjectRequestDTO() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.titleProvided = true;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionProvided = true;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
        this.statusProvided = true;
    }

    public List<Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIds = skillIds;
        this.skillIdsProvided = true;
    }

    public boolean isTitleProvided() {
        return titleProvided;
    }

    public boolean isDescriptionProvided() {
        return descriptionProvided;
    }

    public boolean isStatusProvided() {
        return statusProvided;
    }

    public boolean isSkillIdsProvided() {
        return skillIdsProvided;
    }
}
