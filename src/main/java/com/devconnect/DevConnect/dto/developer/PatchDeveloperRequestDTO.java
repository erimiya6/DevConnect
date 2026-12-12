package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Request body for PATCH /api/v1/developers/{id}.
 *
 * PATCH semantics used in this project:
 *   - Omitted field          → value is NOT changed.
 *   - Field present as null  → the field is explicitly cleared, but only for
 *                              nullable fields (city, githubUrl, linkedInUrl,
 *                              skillIds). Sending null for a required field
 *                              (name, email, phoneNumber, bio,
 *                              yearsOfExperience) returns HTTP 400.
 *
 * Each setter records that the field was provided, so the service can tell the
 * difference between "not sent" and "sent as null". Plain DTO fields cannot do
 * that on their own.
 */
public class PatchDeveloperRequestDTO {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @Email(message = "Email must be a valid email address")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    private String email;

    @Pattern(
            regexp = "^\\+?[0-9][0-9 ()-]{6,19}$",
            message = "Phone number must contain 7 to 20 digits and may start with +"
    )
    private String phoneNumber;

    @Size(max = 2000, message = "Bio must not exceed 2000 characters")
    private String bio;

    @DecimalMin(value = "0.0", message = "Years of experience cannot be negative")
    @DecimalMax(value = "60.0", message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    @Size(max = 100, message = "City must not exceed 100 characters")
    private String city;

    @Size(max = 255, message = "GitHub URL must not exceed 255 characters")
    private String githubUrl;

    @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
    private String linkedInUrl;

    private List<@Positive(message = "Skill id must be a positive number") Long> skillIds;

    private boolean nameProvided;
    private boolean emailProvided;
    private boolean phoneNumberProvided;
    private boolean bioProvided;
    private boolean yearsOfExperienceProvided;
    private boolean cityProvided;
    private boolean githubUrlProvided;
    private boolean linkedInUrlProvided;
    private boolean skillIdsProvided;

    public PatchDeveloperRequestDTO() {
        // Required by Jackson
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.nameProvided = true;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailProvided = true;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberProvided = true;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioProvided = true;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperienceProvided = true;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
        this.cityProvided = true;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlProvided = true;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.linkedInUrlProvided = true;
    }

    public List<Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIds = skillIds;
        this.skillIdsProvided = true;
    }

    public boolean isNameProvided() {
        return nameProvided;
    }

    public boolean isEmailProvided() {
        return emailProvided;
    }

    public boolean isPhoneNumberProvided() {
        return phoneNumberProvided;
    }

    public boolean isBioProvided() {
        return bioProvided;
    }

    public boolean isYearsOfExperienceProvided() {
        return yearsOfExperienceProvided;
    }

    public boolean isCityProvided() {
        return cityProvided;
    }

    public boolean isGithubUrlProvided() {
        return githubUrlProvided;
    }

    public boolean isLinkedInUrlProvided() {
        return linkedInUrlProvided;
    }

    public boolean isSkillIdsProvided() {
        return skillIdsProvided;
    }
}
