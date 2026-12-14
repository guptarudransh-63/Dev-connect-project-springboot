package com.devconnect.DevConnect.dto.developer;

import java.util.List;

public class PatchDeveloperRequest {

    private String name;
    private boolean namePresent;

    private String phoneNumber;
    private boolean phoneNumberPresent;

    private String email;
    private boolean emailPresent;

    private String bio;
    private boolean bioPresent;

    private String city;
    private boolean cityPresent;

    private List<String> skills;
    private boolean skillsPresent;

    private Double yearsOfExperience;
    private boolean yearsOfExperiencePresent;

    private String githubUrl;
    private boolean githubUrlPresent;

    private String linkedInUrl;
    private boolean linkedInUrlPresent;

    public PatchDeveloperRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.namePresent = true;
    }

    public boolean hasName() {
        return namePresent;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.phoneNumberPresent = true;
    }

    public boolean hasPhoneNumber() {
        return phoneNumberPresent;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailPresent = true;
    }

    public boolean hasEmail() {
        return emailPresent;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
        this.bioPresent = true;
    }

    public boolean hasBio() {
        return bioPresent;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
        this.cityPresent = true;
    }

    public boolean hasCity() {
        return cityPresent;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
        this.skillsPresent = true;
    }

    public boolean hasSkills() {
        return skillsPresent;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
        this.yearsOfExperiencePresent = true;
    }

    public boolean hasYearsOfExperience() {
        return yearsOfExperiencePresent;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
        this.githubUrlPresent = true;
    }

    public boolean hasGithubUrl() {
        return githubUrlPresent;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
        this.linkedInUrlPresent = true;
    }

    public boolean hasLinkedInUrl() {
        return linkedInUrlPresent;
    }
}
