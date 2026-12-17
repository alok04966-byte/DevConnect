package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;

import java.time.LocalDateTime;

/**
 * Bounded summary representation of a ProjectMember for ProjectResponseDTO.
 */
public class ProjectMemberSummaryDTO {

    private Long developerId;
    private String developerName;
    private ProjectMemberRole role;
    private LocalDateTime joinedAt;

    public ProjectMemberSummaryDTO() {}

    public ProjectMemberSummaryDTO(
            Long developerId,
            String developerName,
            ProjectMemberRole role,
            LocalDateTime joinedAt) {
        this.developerId = developerId;
        this.developerName = developerName;
        this.role = role;
        this.joinedAt = joinedAt;
    }

    public static ProjectMemberSummaryDTO from(ProjectMember member) {
        if (member == null) {
            return null;
        }
        return new ProjectMemberSummaryDTO(
                member.getDeveloper() != null ? member.getDeveloper().getDeveloperId() : null,
                member.getDeveloper() != null ? member.getDeveloper().getName() : null,
                member.getRole(),
                member.getJoinedAt()
        );
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public String getDeveloperName() {
        return developerName;
    }

    public void setDeveloperName(String developerName) {
        this.developerName = developerName;
    }

    public ProjectMemberRole getRole() {
        return role;
    }

    public void setRole(ProjectMemberRole role) {
        this.role = role;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}
