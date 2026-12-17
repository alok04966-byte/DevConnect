package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request DTO for full project replacement (PUT /api/v1/projects/{id}).
 * All mutable scalar fields and techStack are replaced; optional fields omitted or null are cleared.
 * Server-controlled fields (projectId, createdAt) and existing non-owner memberships are preserved.
 */
public class UpdateProjectRequestDTO {

    @NotBlank(message = "Project title is required and must not be blank")
    @Size(min = 2, max = 150, message = "Project title must be between 2 and 150 characters")
    private String projectTitle;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @NotNull(message = "Owner ID is required")
    private Long ownerId;

    @URL(message = "Please enter a valid GitHub URL")
    private String githubUrl;

    /**
     * Full tech stack replacement as Skill IDs. Null or empty clears the tech stack.
     */
    private List<Long> techStackSkillIds;

    public UpdateProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<Long> getTechStackSkillIds() {
        return techStackSkillIds;
    }

    public void setTechStackSkillIds(List<Long> techStackSkillIds) {
        this.techStackSkillIds = techStackSkillIds;
    }
}
