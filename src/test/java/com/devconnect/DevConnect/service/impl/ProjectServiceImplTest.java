package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.mapper.SkillMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private SkillRepository skillRepository;

    private ProjectServiceImpl projectService;

    @BeforeEach
    void setUp() {
        ProjectMapper mapper = new ProjectMapper(new SkillMapper());
        InputAndSkillHelper helper = new InputAndSkillHelper(skillRepository);
        projectService = new ProjectServiceImpl(projectRepository, developerRepository, mapper, helper);
    }

    @Test
    void createProjectResolvesOwnerMembersAndTechStack() {
        Developer owner = new Developer("Aarav", "aarav@example.com", "111");
        owner.setId(1L);
        Developer member = new Developer("Riya", "riya@example.com", "222");
        member.setId(2L);

        CreateProjectRequest request = new CreateProjectRequest();
        request.setProjectTitle("DevConnect");
        request.setProjectDescription("API project");
        request.setOwnerId(1L);
        request.setSkills(List.of("Java", "Spring Boot"));
        request.setTechStack(List.of("PostgreSQL"));
        request.setMembers(List.of(new ProjectMemberRequest(2L, ProjectMemberRole.MENTOR)));

        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(developerRepository.findById(2L)).thenReturn(Optional.of(member));
        when(projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerId("DevConnect", 1L)).thenReturn(false);
        when(skillRepository.findByNameIgnoreCase("PostgreSQL")).thenReturn(Optional.of(new Skill("PostgreSQL")));
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> {
            Project p = inv.getArgument(0);
            p.setProjectId(10L);
            return p;
        });

        ProjectResponse response = projectService.createProject(request);

        assertEquals(10L, response.getProjectId());
        assertEquals(1L, response.getOwner().getId());
        assertEquals(1, response.getMembers().size());
        assertEquals(ProjectMemberRole.MENTOR, response.getMembers().get(0).getRole());
    }

    @Test
    void createProjectDuplicateTitleForSameOwnerThrowsConflict() {
        Developer owner = new Developer("Aarav", "aarav@example.com", "111");
        owner.setId(1L);

        CreateProjectRequest request = new CreateProjectRequest();
        request.setProjectTitle("DevConnect");
        request.setProjectDescription("API project");
        request.setOwnerId(1L);

        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerId("DevConnect", 1L)).thenReturn(true);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> projectService.createProject(request)
        );
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void getProjectsByDeveloperIdMissingDeveloperThrowsNotFound() {
        when(developerRepository.existsById(77L)).thenReturn(false);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> projectService.getProjectByDeveloperId(77L)
        );
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void getProjectsByDeveloperIdReturnsSummaries() {
        Developer owner = new Developer("Aarav", "aarav@example.com", "111");
        owner.setId(1L);

        Project project = new Project();
        project.setProjectId(10L);
        project.setProjectTitle("DevConnect");
        project.setProjectDescription("API");
        project.setProjectOwner(owner);

        when(developerRepository.existsById(1L)).thenReturn(true);
        when(projectRepository.findProjectsByDeveloperId(1L)).thenReturn(List.of(project));

        List<ProjectSummaryResponse> results = projectService.getProjectByDeveloperId(1L);

        assertEquals(1, results.size());
        assertEquals("Aarav", results.get(0).getOwnerName());
    }

    @Test
    void replaceAndPatchProjectBehavior() {
        Developer owner = new Developer("Aarav", "aarav@example.com", "111");
        owner.setId(1L);

        Project existing = new Project();
        existing.setProjectId(10L);
        existing.setProjectTitle("Old Title");
        existing.setProjectDescription("Old Desc");
        existing.setProjectOwner(owner);
        existing.setGitHubUrl("https://github.com/old");

        when(projectRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerIdAndProjectIdNot("New Title", 1L, 10L))
                .thenReturn(false);
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        ReplaceProjectRequest replaceRequest = new ReplaceProjectRequest();
        replaceRequest.setProjectTitle("New Title");
        replaceRequest.setProjectDescription("New Desc");
        replaceRequest.setOwnerId(1L);
        replaceRequest.setGitHubUrl("https://github.com/new");

        ProjectResponse replaced = projectService.replaceProject(10L, replaceRequest);
        assertEquals("New Title", replaced.getProjectTitle());
        assertEquals("https://github.com/new", replaced.getGitHubUrl());

        PatchProjectRequest patchRequest = new PatchProjectRequest();
        patchRequest.setGitHubUrl(null);

        ProjectResponse patched = projectService.updateProject(10L, patchRequest);
        assertEquals("New Title", patched.getProjectTitle());
        assertNull(patched.getGitHubUrl());
    }
}
