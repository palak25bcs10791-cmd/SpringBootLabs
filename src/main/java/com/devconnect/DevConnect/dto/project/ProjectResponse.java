package com.devconnect.DevConnect.dto.project;

import java.time.LocalDateTime;
import java.util.List;

/** What the API sends back for a project. The owner is a small summary (id + name), not the full entity. */
public record ProjectResponse(
        Long projectId,
        String projectTitle,
        String projectDescription,
        List<String> skills,
        List<String> techStack,
        Long ownerId,
        String ownerName,
        List<Long> memberIds,
        String gitHubUrl,
        LocalDateTime projectCreatedAt
) {}
