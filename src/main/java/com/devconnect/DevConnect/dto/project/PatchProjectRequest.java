package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Body for PATCH /api/v1/projects/{projectId}  (PARTIAL update).
 *
 * NULL RULE: a field that is missing OR explicitly null means "leave it unchanged".
 * For skills / techStack: omitted/null = unchanged, [] = clear the list, ["x"] = replace the list.
 */
public record PatchProjectRequest(

        @Size(max = 255, message = "Project title must not exceed 255 characters")
        @Pattern(regexp = "(?s).*\\S.*", message = "Project title must not be blank")
        String projectTitle,

        @Size(max = 1000, message = "Project description must not exceed 1000 characters")
        @Pattern(regexp = "(?s).*\\S.*", message = "Project description must not be blank")
        String projectDescription,

        List<String> skills,

        List<String> techStack,

        @Size(max = 255, message = "Github URL must not exceed 255 characters")
        String gitHubUrl,

        Long ownerId
) {}
