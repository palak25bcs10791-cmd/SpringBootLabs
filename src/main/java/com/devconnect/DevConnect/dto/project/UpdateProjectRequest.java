package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Body for PUT /api/v1/projects/{projectId}  (FULL update).
 * Required fields must be sent. Optional ones left out (skills, techStack, gitHubUrl) become empty.
 */
public record UpdateProjectRequest(

        @NotBlank(message = "Project title is required and must not be blank")
        @Size(max = 255, message = "Project title must not exceed 255 characters")
        String projectTitle,

        @NotBlank(message = "Project description is required and must not be blank")
        @Size(max = 1000, message = "Project description must not exceed 1000 characters")
        String projectDescription,

        List<String> skills,

        List<String> techStack,

        @Size(max = 255, message = "Github URL must not exceed 255 characters")
        String gitHubUrl,

        @NotNull(message = "ownerId is required")
        Long ownerId
) {}
