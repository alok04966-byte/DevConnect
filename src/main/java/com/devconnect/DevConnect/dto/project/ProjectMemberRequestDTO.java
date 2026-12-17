package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectMemberRole;
import jakarta.validation.constraints.NotNull;

/**
 * Input DTO representing a developer membership assignment on a project.
 */
public class ProjectMemberRequestDTO {

    @NotNull(message = "Developer ID is required for a project member")
    private Long developerId;

    @NotNull(message = "Role is required for a project member")
    private ProjectMemberRole role;

    public ProjectMemberRequestDTO() {}

    public ProjectMemberRequestDTO(Long developerId, ProjectMemberRole role) {
        this.developerId = developerId;
        this.role = role;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public ProjectMemberRole getRole() {
        return role;
    }

    public void setRole(ProjectMemberRole role) {
        this.role = role;
    }
}
