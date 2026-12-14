package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class DeveloperMapper {

    private final SkillMapper skillMapper;

    public DeveloperMapper(SkillMapper skillMapper) {
        this.skillMapper = skillMapper;
    }

    public DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setEmail(developer.getEmail());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setSkills(skillMapper.toResponseList(developer.getSkills()));
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGithubInURL());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setOwnedProjectIds(extractOwnedProjectIds(developer.getOwnedProjects()));
        response.setJoinedProjectIds(extractJoinedProjectIds(developer.getJoinedProjects()));
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }

    public DeveloperSummaryResponse toSummaryResponse(Developer developer) {
        DeveloperSummaryResponse response = new DeveloperSummaryResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setSkills(skillMapper.toResponseList(developer.getSkills()));
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGithubInURL());
        response.setLinkedInUrl(developer.getLinkedInURL());
        return response;
    }

    private List<Long> extractOwnedProjectIds(List<Project> ownedProjects) {
        if (ownedProjects == null || ownedProjects.isEmpty()) {
            return Collections.emptyList();
        }
        return ownedProjects.stream()
                .map(Project::getProjectId)
                .toList();
    }

    private List<Long> extractJoinedProjectIds(List<ProjectMember> joinedProjects) {
        if (joinedProjects == null || joinedProjects.isEmpty()) {
            return Collections.emptyList();
        }
        return joinedProjects.stream()
                .map(member -> member.getProject().getProjectId())
                .toList();
    }
}
