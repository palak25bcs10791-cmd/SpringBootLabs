package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Body for POST /api/v1/projects. No projectId / createdAt - server controlled. */
public record CreateProjectRequest(

        @NotBlank(message = "Project title is required and must not be blank")
        @Size(max = 255, message = "Project title must not exceed 255 characters")
        String projectTitle,

        @NotBlank(message = "Project description is required and must not be blank")
        @Size(max = 1000, message = "Project description must not exceed 1000 characters")
        String projectDescription,

        // Plain-text skill tags, e.g. ["java", "postgres"]
        List<String> skills,

        // Skill NAMES for the tech stack. Unknown skills are created automatically.
        List<String> techStack,

        @Size(max = 255, message = "Github URL must not exceed 255 characters")
        String gitHubUrl,

        // The ID of the developer who owns this project (must exist)
        @NotNull(message = "ownerId is required")
        Long ownerId
) {}
