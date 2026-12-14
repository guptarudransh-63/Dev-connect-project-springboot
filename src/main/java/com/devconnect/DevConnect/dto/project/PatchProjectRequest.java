package com.devconnect.DevConnect.dto.project;

import java.util.List;

public class PatchProjectRequest {

    private String projectTitle;
    private boolean projectTitlePresent;

    private String projectDescription;
    private boolean projectDescriptionPresent;

    private Long ownerId;
    private boolean ownerIdPresent;

    private List<String> skills;
    private boolean skillsPresent;

    private List<String> techStack;
    private boolean techStackPresent;

    private String gitHubUrl;
    private boolean gitHubUrlPresent;

    private List<ProjectMemberRequest> members;
    private boolean membersPresent;

    public PatchProjectRequest() {
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
        this.projectTitlePresent = true;
    }

    public boolean hasProjectTitle() {
        return projectTitlePresent;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
        this.projectDescriptionPresent = true;
    }

    public boolean hasProjectDescription() {
        return projectDescriptionPresent;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdPresent = true;
    }

    public boolean hasOwnerId() {
        return ownerIdPresent;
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

    public List<String> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<String> techStack) {
        this.techStack = techStack;
        this.techStackPresent = true;
    }

    public boolean hasTechStack() {
        return techStackPresent;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
        this.gitHubUrlPresent = true;
    }

    public boolean hasGitHubUrl() {
        return gitHubUrlPresent;
    }

    public List<ProjectMemberRequest> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberRequest> members) {
        this.members = members;
        this.membersPresent = true;
    }

    public boolean hasMembers() {
        return membersPresent;
    }
}
