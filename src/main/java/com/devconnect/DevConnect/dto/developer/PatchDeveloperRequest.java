package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Body for PATCH /api/v1/developers/{id}  (PARTIAL update).
 *
 * NULL RULE: a field that is missing OR explicitly null means "leave it unchanged".
 * (You cannot clear a field with PATCH - use PUT for that.)
 * For skills: omitted/null = unchanged, [] = remove all skills, ["Java"] = replace the list.
 */
public record PatchDeveloperRequest(

        @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
        @Pattern(regexp = "(?s).*\\S.*", message = "Name must not be blank")
        String name,

        @Email(message = "Email must be a valid email address")
        @Size(max = 100, message = "Email must not exceed 100 characters")
        String email,

        @Size(max = 20, message = "Phone number must not exceed 20 characters")
        @Pattern(regexp = "(?s).*\\S.*", message = "Phone number must not be blank")
        String phoneNumber,

        @Size(max = 1000, message = "Bio must not exceed 1000 characters")
        @Pattern(regexp = "(?s).*\\S.*", message = "Bio must not be blank")
        String bio,

        @PositiveOrZero(message = "Years of experience cannot be negative")
        @Max(value = 60, message = "Years of experience cannot exceed 60")
        Integer yearsOfExperience,

        @Size(max = 100, message = "City must not exceed 100 characters")
        String city,

        @Size(max = 255, message = "Github URL must not exceed 255 characters")
        String githubUrl,

        @Size(max = 255, message = "LinkedIn URL must not exceed 255 characters")
        String linkedInUrl,

        List<String> skills
) {}
