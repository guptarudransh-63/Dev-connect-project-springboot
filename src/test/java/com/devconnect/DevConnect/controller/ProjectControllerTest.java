package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.common.SkillResponse;
import com.devconnect.DevConnect.dto.project.OwnerSummaryResponse;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectMemberResponse;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponse;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @Test
    void createProjectReturnsCreated() throws Exception {
        ProjectResponse response = buildProjectResponse();
        when(projectService.createProject(any())).thenReturn(response);

        String body = """
                {
                  "projectTitle": "DevConnect API",
                  "projectDescription": "Developer collaboration platform",
                  "ownerId": 1,
                  "skills": ["Java", "Spring Boot"],
                  "techStack": ["PostgreSQL"],
                  "gitHubUrl": "https://github.com/org/devconnect",
                  "members": [
                    { "developerId": 2, "role": "MEMBER" }
                  ]
                }
                """;

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId").value(10))
                .andExpect(jsonPath("$.owner.id").value(1))
                .andExpect(jsonPath("$.members[0].developerId").value(2));
    }

    @Test
    void getAllProjectsReturnsList() throws Exception {
        ProjectSummaryResponse summary = buildProjectSummary();
        when(projectService.getAllProjects()).thenReturn(List.of(summary));

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectId").value(10))
                .andExpect(jsonPath("$[0].ownerId").value(1));
    }

    @Test
    void getProjectByIdNotFoundReturns404() throws Exception {
        when(projectService.getProjectById(999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));

        mockMvc.perform(get("/api/v1/projects/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getProjectsBySkillReturnsList() throws Exception {
        when(projectService.getProjectBySkill("Spring Boot"))
                .thenReturn(List.of(buildProjectSummary()));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "Spring Boot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectTitle").value("DevConnect API"));
    }

    @Test
    void getProjectsByDeveloperIdReturnsList() throws Exception {
        when(projectService.getProjectByDeveloperId(1L))
                .thenReturn(List.of(buildProjectSummary()));

        mockMvc.perform(get("/api/v1/projects/developer/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectId").value(10));
    }

    @Test
    void replaceProjectReturnsUpdated() throws Exception {
        when(projectService.replaceProject(eq(10L), any())).thenReturn(buildProjectResponse());

        String body = """
                {
                  "projectTitle": "DevConnect API v2",
                  "projectDescription": "Updated description",
                  "ownerId": 1,
                  "skills": ["Java"],
                  "techStack": ["PostgreSQL"]
                }
                """;

        mockMvc.perform(put("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(10));
    }

    @Test
    void patchProjectTracksOmittedAndExplicitNullFields() throws Exception {
        when(projectService.updateProject(eq(10L), any())).thenReturn(buildProjectResponse());

        String body = """
                {
                  "projectTitle": "Updated Title",
                  "gitHubUrl": null
                }
                """;

        mockMvc.perform(patch("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        ArgumentCaptor<PatchProjectRequest> captor = ArgumentCaptor.forClass(PatchProjectRequest.class);
        verify(projectService).updateProject(eq(10L), captor.capture());

        PatchProjectRequest captured = captor.getValue();
        assertTrue(captured.hasProjectTitle());
        assertTrue(captured.hasGitHubUrl());
        assertNull(captured.getGitHubUrl());
        assertFalse(captured.hasProjectDescription());
        assertFalse(captured.hasOwnerId());
        assertFalse(captured.hasMembers());
    }

    private ProjectResponse buildProjectResponse() {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(10L);
        response.setProjectTitle("DevConnect API");
        response.setProjectDescription("Developer collaboration platform");
        response.setSkills(List.of("Java", "Spring Boot"));
        response.setTechStack(List.of(new SkillResponse(1L, "PostgreSQL", null)));
        response.setOwner(new OwnerSummaryResponse(1L, "Aarav Mehta", "aarav@example.com"));
        response.setMembers(List.of(
                new ProjectMemberResponse(2L, "Riya Sharma", ProjectMemberRole.MEMBER, LocalDateTime.now())
        ));
        response.setGitHubUrl("https://github.com/org/devconnect");
        response.setProjectCreatedAt(LocalDateTime.now());
        return response;
    }

    private ProjectSummaryResponse buildProjectSummary() {
        ProjectSummaryResponse summary = new ProjectSummaryResponse();
        summary.setProjectId(10L);
        summary.setProjectTitle("DevConnect API");
        summary.setProjectDescription("Developer collaboration platform");
        summary.setSkills(List.of("Java", "Spring Boot"));
        summary.setTechStack(List.of(new SkillResponse(1L, "PostgreSQL", null)));
        summary.setOwnerId(1L);
        summary.setOwnerName("Aarav Mehta");
        summary.setMemberCount(1);
        summary.setProjectCreatedAt(LocalDateTime.now());
        return summary;
    }
}
