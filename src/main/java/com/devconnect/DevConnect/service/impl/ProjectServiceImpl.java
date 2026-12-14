package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              ProjectMapper projectMapper,
                              SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long projectId) {
        return projectMapper.toResponse(findProjectOrThrow(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Query parameter 'skill' must not be blank");
        }
        return projectRepository.searchBySkill(skill.trim()).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectByDeveloperId(Long developerId) {
        // Unknown developer -> 404. Known developer with no projects -> 200 with an empty list.
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found with id " + developerId);
        }
        return projectRepository.findProjectsByDeveloperId(developerId).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        Developer owner = findDeveloperOrThrow(request.ownerId());
        String title = request.projectTitle().trim();

        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwner_Id(title, owner.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This developer already owns a project with this title");
        }

        Project project = projectMapper.toEntity(request);
        project.setProjectOwner(owner);
        project.getTechStack().addAll(skillResolver.resolve(request.techStack()));

        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponse replaceProject(Long projectId, UpdateProjectRequest request) {
        Project project = findProjectOrThrow(projectId);
        Developer owner = findDeveloperOrThrow(request.ownerId());

        checkTitleFree(request.projectTitle().trim(), owner.getId(), projectId);

        // projectId and projectCreatedAt are never touched, so they are preserved
        projectMapper.applyReplace(project, request);
        project.setProjectOwner(owner);
        replaceTechStack(project, request.techStack());

        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        Project project = findProjectOrThrow(projectId);

        // Work out what the final owner + title will be, then check for duplicates
        Developer owner = (request.ownerId() != null)
                ? findDeveloperOrThrow(request.ownerId())
                : project.getProjectOwner();
        String title = (request.projectTitle() != null)
                ? request.projectTitle().trim()
                : project.getProjectTitle();
        checkTitleFree(title, owner.getId(), projectId);

        projectMapper.applyPatch(project, request);
        project.setProjectOwner(owner);
        if (request.techStack() != null) {        // null = leave techStack unchanged
            replaceTechStack(project, request.techStack());
        }

        return projectMapper.toResponse(projectRepository.save(project));
    }

    // ─── helpers ─────────────────────────────────────────────────

    private Project findProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found with id " + projectId));
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found with id " + developerId));
    }

    private void checkTitleFree(String title, Long ownerId, Long currentProjectId) {
        if (projectRepository.existsByProjectTitleIgnoreCaseAndProjectOwner_IdAndProjectIdNot(
                title, ownerId, currentProjectId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This developer already owns another project with this title");
        }
    }

    private void replaceTechStack(Project project, List<String> skillNames) {
        project.getTechStack().clear();
        project.getTechStack().addAll(skillResolver.resolve(skillNames));
    }
}
