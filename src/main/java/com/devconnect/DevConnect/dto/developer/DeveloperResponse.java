package com.devconnect.DevConnect.dto.developer;

import java.time.LocalDateTime;
import java.util.List;

/**
 * What the API sends back. Related data is shown as simple names / IDs,
 * never as full entities (that would loop forever: developer -> projects -> developer ...).
 */
public record DeveloperResponse(
        Long id,
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        Integer yearsOfExperience,
        String githubUrl,
        String linkedInUrl,
        List<String> skills,
        List<Long> ownedProjectIds,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
