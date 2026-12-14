package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Converts between Project entities and DTOs.
 * The owner and the techStack (they need the database) are set by the service.
 */
@Component
public class ProjectMapper {

    // DTO -> NEW entity (owner + techStack are added by the service)
    public Project toEntity(CreateProjectRequest r) {
        Project p = new Project();
        p.setProjectTitle(r.projectTitle().trim());
        p.setProjectDescription(r.projectDescription());
        p.setGitHubUrl(r.gitHubUrl());
        replaceSkills(p, r.skills());
        return p;
    }

    // PUT: overwrite every editable field (owner + techStack handled by the service)
    public void applyReplace(Project p, UpdateProjectRequest r) {
        p.setProjectTitle(r.projectTitle().trim());
        p.setProjectDescription(r.projectDescription());
        p.setGitHubUrl(r.gitHubUrl());
        replaceSkills(p, r.skills());
    }

    // PATCH: only overwrite what was sent (non-null)
    public void applyPatch(Project p, PatchProjectRequest r) {
        if (r.projectTitle() != null) p.setProjectTitle(r.projectTitle().trim());
        if (r.projectDescription() != null) p.setProjectDescription(r.projectDescription());
        if (r.gitHubUrl() != null) p.setGitHubUrl(r.gitHubUrl());
        if (r.skills() != null) replaceSkills(p, r.skills());
    }

    // entity -> response DTO (call inside a @Transactional method: it reads lazy data)
    public ProjectResponse toResponse(Project p) {
        return new ProjectResponse(
                p.getProjectId(),
                p.getProjectTitle(),
                p.getProjectDescription(),
                new ArrayList<>(p.getSkills()),
                p.getTechStack().stream().map(Skill::getName).toList(),
                p.getProjectOwner().getId(),
                p.getProjectOwner().getName(),
                p.getMembers().stream().map(m -> m.getDeveloper().getId()).toList(),
                p.getGitHubUrl(),
                p.getProjectCreatedAt()
        );
    }

    // Clears the list and refills it with trimmed, de-duplicated, non-blank skill tags
    private void replaceSkills(Project p, List<String> skills) {
        p.getSkills().clear();
        if (skills == null) {
            return;
        }
        Map<String, String> unique = new LinkedHashMap<>();
        for (String s : skills) {
            if (s != null && !s.isBlank()) {
                unique.putIfAbsent(s.trim().toLowerCase(), s.trim());
            }
        }
        p.getSkills().addAll(unique.values());
    }
}
