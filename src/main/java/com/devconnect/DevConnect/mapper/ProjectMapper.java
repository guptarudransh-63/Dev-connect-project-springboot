package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.OwnerSummaryResponse;
import com.devconnect.DevConnect.dto.project.ProjectMemberResponse;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponse;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class ProjectMapper {

    private final SkillMapper skillMapper;

    public ProjectMapper(SkillMapper skillMapper) {
        this.skillMapper = skillMapper;
    }

    public ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setSkills(project.getSkills() == null ? Collections.emptyList() : new ArrayList<>(project.getSkills()));
        response.setTechStack(skillMapper.toResponseList(project.getTechStack()));
        response.setOwner(toOwnerSummary(project.getProjectOwner()));
        response.setMembers(toMemberResponses(project.getMembers()));
        response.setGitHubUrl(project.getGitHubUrl());
        response.setProjectCreatedAt(project.getProjectCreatedAt());
        return response;
    }

    public ProjectSummaryResponse toSummaryResponse(Project project) {
        ProjectSummaryResponse response = new ProjectSummaryResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setSkills(project.getSkills() == null ? Collections.emptyList() : new ArrayList<>(project.getSkills()));
        response.setTechStack(skillMapper.toResponseList(project.getTechStack()));
        if (project.getProjectOwner() != null) {
            response.setOwnerId(project.getProjectOwner().getId());
            response.setOwnerName(project.getProjectOwner().getName());
        }
        response.setMemberCount(project.getMembers() == null ? 0 : project.getMembers().size());
        response.setGitHubUrl(project.getGitHubUrl());
        response.setProjectCreatedAt(project.getProjectCreatedAt());
        return response;
    }

    private OwnerSummaryResponse toOwnerSummary(Developer owner) {
        if (owner == null) {
            return null;
        }
        return new OwnerSummaryResponse(owner.getId(), owner.getName(), owner.getEmail());
    }

    private List<ProjectMemberResponse> toMemberResponses(List<ProjectMember> members) {
        if (members == null || members.isEmpty()) {
            return Collections.emptyList();
        }
        return members.stream()
                .map(member -> new ProjectMemberResponse(
                        member.getDeveloper().getId(),
                        member.getDeveloper().getName(),
                        member.getRole(),
                        member.getJoinedAt()
                ))
                .toList();
    }
}
