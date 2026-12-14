package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;

import java.util.List;

public interface ProjectService {

    List<ProjectSummaryResponse> getAllProjects();

    ProjectResponse getProjectById(Long projectId);

    List<ProjectSummaryResponse> getProjectBySkill(String skill);

    List<ProjectSummaryResponse> getProjectByDeveloperId(Long developerId);

    ProjectResponse createProject(CreateProjectRequest request);

    ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request);

    ProjectResponse updateProject(Long projectId, PatchProjectRequest request);
}
