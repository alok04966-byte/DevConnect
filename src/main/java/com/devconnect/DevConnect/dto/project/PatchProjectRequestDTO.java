package com.devconnect.DevConnect.dto.project;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request DTO for partial project updates (PATCH /api/v1/projects/{id}).
 * <p>
 * Semantics:
 * - Omitted fields remain unchanged.
 * - Explicit null on optional fields (githubUrl) clears the field to null;
 *   explicit null or empty list on techStackSkillIds clears the tech stack.
 * - Explicit null on required/non-nullable fields (projectTitle, description, ownerId)
 *   is rejected with 400 Bad Request.
 */
public class PatchProjectRequestDTO {

    @Size(min = 2, max = 150, message = "Project title must be between 2 and 150 characters")
    private String projectTitle;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    private Long ownerId;

    @URL(message = "Please enter a valid GitHub URL")
    private String githubUrl;

    private List<Long> techStackSkillIds;

    @JsonIgnore
    private boolean projectTitlePresent;
    @JsonIgnore
    private boolean descriptionPresent;
    @JsonIgnore
    private boolean ownerIdPresent;
    @JsonIgnore
    private boolean githubUrlPresent;
    @JsonIgnore
    private boolean techStackSkillIdsPresent;

    public PatchProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        this.projectTitlePresent = true;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionPresent = true;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdPresent = true;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlPresent = true;
    }

    public List<Long> getTechStackSkillIds() {
        return techStackSkillIds;
    }

    public void setTechStackSkillIds(List<Long> techStackSkillIds) {
        this.techStackSkillIds = techStackSkillIds;
        this.techStackSkillIdsPresent = true;
    }

    @JsonIgnore
    public boolean isProjectTitlePresent() {
        return projectTitlePresent;
    }

    @JsonIgnore
    public boolean isDescriptionPresent() {
        return descriptionPresent;
    }

    @JsonIgnore
    public boolean isOwnerIdPresent() {
        return ownerIdPresent;
    }

    @JsonIgnore
    public boolean isGithubUrlPresent() {
        return githubUrlPresent;
    }

    @JsonIgnore
    public boolean isTechStackSkillIdsPresent() {
        return techStackSkillIdsPresent;
    }
}
