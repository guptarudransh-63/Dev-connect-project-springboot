package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ProjectSummaryResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;
    private final InputAndSkillHelper helper;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            ProjectMapper projectMapper,
            InputAndSkillHelper helper
    ) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
        this.helper = helper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(projectMapper::toSummaryResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        Project project = findProjectOrThrow(projectId);
        return projectMapper.toResponse(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getProjectBySkill(String skill) {
        String normalizedSkill = helper.requireNonBlank(skill, "skill");
        return projectRepository.findBySkill(normalizedSkill).stream()
                .map(projectMapper::toSummaryResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectSummaryResponse> getProjectByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found with id: " + developerId);
        }
        return projectRepository.findProjectsByDeveloperId(developerId).stream()
                .map(projectMapper::toSummaryResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        String title = helper.requireNonBlank(request.getProjectTitle(), "projectTitle");
        String description = helper.requireNonBlank(request.getProjectDescription(), "projectDescription");
        Developer owner = resolveOwner(request.getOwnerId());

        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerId(title, owner.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A project with this title already exists for the specified owner"
            );
        }

        Project project = new Project();
        project.setProjectTitle(title);
        project.setProjectDescription(description);
        project.setProjectOwner(owner);
        project.setGitHubUrl(helper.trimToNull(request.getGitHubUrl()));
        project.setSkills(helper.normalizeSkillNames(request.getSkills()));
        project.setTechStack(helper.resolveSkillEntities(request.getTechStack()));
        syncMembers(project, request.getMembers());

        Project saved = projectRepository.save(project);
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        Project existing = findProjectOrThrow(projectId);

        String title = helper.requireNonBlank(request.getProjectTitle(), "projectTitle");
        String description = helper.requireNonBlank(request.getProjectDescription(), "projectDescription");
        Developer owner = resolveOwner(request.getOwnerId());

        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerIdAndProjectIdNot(
                title, owner.getId(), projectId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A project with this title already exists for the specified owner"
            );
        }

        existing.setProjectTitle(title);
        existing.setProjectDescription(description);
        existing.setProjectOwner(owner);
        existing.setGitHubUrl(helper.trimToNull(request.getGitHubUrl()));
        existing.setSkills(helper.normalizeSkillNames(request.getSkills()));
        existing.setTechStack(helper.resolveSkillEntities(request.getTechStack()));
        syncMembers(existing, request.getMembers());

        Project saved = projectRepository.save(existing);
        return projectMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        Project existing = findProjectOrThrow(projectId);

        String targetTitle = request.hasProjectTitle()
                ? helper.requireNonBlank(request.getProjectTitle(), "projectTitle")
                : existing.getProjectTitle();

        Developer targetOwner = request.hasOwnerId()
                ? resolveOwner(request.getOwnerId())
                : existing.getProjectOwner();

        if (request.hasProjectTitle() || request.hasOwnerId()) {
            if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwnerIdAndProjectIdNot(
                    targetTitle, targetOwner.getId(), projectId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "A project with this title already exists for the specified owner"
                );
            }
        }

        existing.setProjectTitle(targetTitle);
        existing.setProjectOwner(targetOwner);

        if (request.hasProjectDescription()) {
            existing.setProjectDescription(
                    helper.requireNonBlank(request.getProjectDescription(), "projectDescription")
            );
        }
        if (request.hasGitHubUrl()) {
            existing.setGitHubUrl(helper.trimToNull(request.getGitHubUrl()));
        }
        if (request.hasSkills()) {
            existing.setSkills(helper.normalizeSkillNames(request.getSkills()));
        }
        if (request.hasTechStack()) {
            existing.setTechStack(helper.resolveSkillEntities(request.getTechStack()));
        }
        if (request.hasMembers()) {
            syncMembers(existing, request.getMembers());
        }

        Project saved = projectRepository.save(existing);
        return projectMapper.toResponse(saved);
    }

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found with id: " + projectId
                ));
    }

    private Developer resolveOwner(Long ownerId) {
        if (ownerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Owner developer not found with id: " + ownerId
                ));
    }

    private void syncMembers(Project project, List<ProjectMemberRequest> memberRequests) {
        if (memberRequests == null || memberRequests.isEmpty()) {
            project.getMembers().clear();
            return;
        }

        Set<Long> requestedDeveloperIds = new HashSet<>();
        Map<Long, ProjectMember> existingByDeveloperId = new HashMap<>();
        for (ProjectMember existingMember : project.getMembers()) {
            existingByDeveloperId.put(existingMember.getDeveloper().getId(), existingMember);
        }

        for (ProjectMemberRequest memberReq : memberRequests) {
            if (memberReq == null || memberReq.getDeveloperId() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each member must specify developerId");
            }
            if (!requestedDeveloperIds.add(memberReq.getDeveloperId())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Duplicate developerId in project members: " + memberReq.getDeveloperId()
                );
            }
        }

        project.getMembers().removeIf(member -> !requestedDeveloperIds.contains(member.getDeveloper().getId()));

        for (ProjectMemberRequest memberReq : memberRequests) {
            Long developerId = memberReq.getDeveloperId();
            ProjectMemberRole role = memberReq.getRole() != null ? memberReq.getRole() : ProjectMemberRole.MEMBER;
            ProjectMember existingMember = existingByDeveloperId.get(developerId);
            if (existingMember != null) {
                existingMember.setRole(role);
            } else {
                Developer developer = developerRepository.findById(developerId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Member developer not found with id: " + developerId
                        ));
                ProjectMember newMember = new ProjectMember();
                newMember.setProject(project);
                newMember.setDeveloper(developer);
                newMember.setRole(role);
                project.getMembers().add(newMember);
            }
        }
    }
}
