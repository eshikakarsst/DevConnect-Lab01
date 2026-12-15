package com.devconnect.DevConnect.dto.developer;

import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class DeveloperPatchRequestDTO {

    @Size(min = 2, max = 100)
    private String name;
    private boolean nameProvided;

    @Email
    private String email;
    private boolean emailProvided;

    @Pattern(regexp = "^[0-9]{10}$")
    private String phoneNumber;
    private boolean phoneNumberProvided;

    @Size(max = 2000)
    private String bio;
    private boolean bioProvided;

    @DecimalMin("0.0")
    @DecimalMax("60.0")
    private Double yearsOfExperience;
    private boolean yearsOfExperienceProvided;

    @Pattern(
            regexp = "^[a-zA-Z0-9]([a-zA-Z0-9-]{0,37}[a-zA-Z0-9])?$"
    )
    private String gitHubUrl;
    private boolean gitHubUrlProvided;

    @Size(max = 255)
    private String linkedInUrl;
    private boolean linkedInUrlProvided;

    private String city;
    private boolean cityProvided;

    public String getName() {
        return name;
    }

    @JsonSetter("name")
    public void setName(String name) {
        this.name = name;
        this.nameProvided = true;
    }

    public boolean hasName() {
        return nameProvided;
    }

    public String getEmail() {
        return email;
    }

    @JsonSetter("email")
    public void setEmail(String email) {
        this.email = email;
        this.emailProvided = true;
    }

    public boolean hasEmail() {
        return emailProvided;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    @JsonSetter("phoneNumber")
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberProvided = true;
    }

    public boolean hasPhoneNumber() {
        return phoneNumberProvided;
    }

    public String getBio() {
        return bio;
    }

    @JsonSetter("bio")
    public void setBio(String bio) {
        this.bio = bio;
        this.bioProvided = true;
    }

    public boolean hasBio() {
        return bioProvided;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    @JsonSetter("yearsOfExperience")
    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperienceProvided = true;
    }

    public boolean hasYearsOfExperience() {
        return yearsOfExperienceProvided;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    @JsonSetter("gitHubUrl")
    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
        this.gitHubUrlProvided = true;
    }

    public boolean hasGitHubUrl() {
        return gitHubUrlProvided;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    @JsonSetter("linkedInUrl")
    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.linkedInUrlProvided = true;
    }

    public boolean hasLinkedInUrl() {
        return linkedInUrlProvided;
    }

    public String getCity() {
        return city;
    }

    @JsonSetter("city")
    public void setCity(String city) {
        this.city = city;
        this.cityProvided = true;
    }

    public boolean hasCity() {
        return cityProvided;
    }
}
