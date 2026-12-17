package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request DTO for partial developer updates (PATCH /api/v1/developers/{id}).
 * <p>
 * Semantics:
 * - Omitted fields remain unchanged (presence flags stay false).
 * - Explicit null on optional fields (githubUrl, linkedInUrl) clears the field to null;
 *   explicit null or empty list on skillIds clears associated skills.
 * - Explicit null on required/non-nullable fields (name, email, phoneNumber, bio, yearsOfExperience)
 *   is rejected with 400 Bad Request.
 */
public class PatchDeveloperRequestDTO {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Email(message = "Email must be a valid email address.")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @Size(min = 8, max = 16, message = "Phone number must be between 8 and 16 length")
    @Pattern(
            regexp = "^\\+[1-9]\\d{6,14}$",
            message = "Phone number must be in valid E.164 international format (e.g., +919876543210)"
    )
    private String phoneNumber;

    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    private String bio;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    @URL(message = "Please enter a valid URL")
    private String linkedInUrl;

    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    private List<Long> skillIds;

    @JsonIgnore
    private boolean namePresent;
    @JsonIgnore
    private boolean emailPresent;
    @JsonIgnore
    private boolean phoneNumberPresent;
    @JsonIgnore
    private boolean bioPresent;
    @JsonIgnore
    private boolean githubUrlPresent;
    @JsonIgnore
    private boolean linkedInUrlPresent;
    @JsonIgnore
    private boolean yearsOfExperiencePresent;
    @JsonIgnore
    private boolean skillIdsPresent;

    public PatchDeveloperRequestDTO() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.namePresent = true;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailPresent = true;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberPresent = true;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioPresent = true;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlPresent = true;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.linkedInUrlPresent = true;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperiencePresent = true;
    }

    public List<Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIds = skillIds;
        this.skillIdsPresent = true;
    }

    @JsonIgnore
    public boolean isNamePresent() {
        return namePresent;
    }

    @JsonIgnore
    public boolean isEmailPresent() {
        return emailPresent;
    }

    @JsonIgnore
    public boolean isPhoneNumberPresent() {
        return phoneNumberPresent;
    }

    @JsonIgnore
    public boolean isBioPresent() {
        return bioPresent;
    }

    @JsonIgnore
    public boolean isGithubUrlPresent() {
        return githubUrlPresent;
    }

    @JsonIgnore
    public boolean isLinkedInUrlPresent() {
        return linkedInUrlPresent;
    }

    @JsonIgnore
    public boolean isYearsOfExperiencePresent() {
        return yearsOfExperiencePresent;
    }

    @JsonIgnore
    public boolean isSkillIdsPresent() {
        return skillIdsPresent;
    }
}
