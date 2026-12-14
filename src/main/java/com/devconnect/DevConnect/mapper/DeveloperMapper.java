package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

/**
 * Converts between Developer entities and DTOs.
 * Skills are NOT handled here (they need the database) - the service does that.
 * Server-managed fields (id, createdAt) are never touched by the apply methods.
 */
@Component
public class DeveloperMapper {

    // DTO -> NEW entity
    public Developer toEntity(CreateDeveloperRequest r) {
        Developer d = new Developer();
        fillAll(d, r.name(), r.email(), r.phoneNumber(), r.bio(), r.city(),
                r.yearsOfExperience(), r.githubUrl(), r.linkedInUrl());
        return d;
    }

    // PUT: overwrite every editable field on the EXISTING entity
    public void applyReplace(Developer d, UpdateDeveloperRequest r) {
        fillAll(d, r.name(), r.email(), r.phoneNumber(), r.bio(), r.city(),
                r.yearsOfExperience(), r.githubUrl(), r.linkedInUrl());
    }

    // PATCH: only overwrite the fields that were actually sent (non-null)
    public void applyPatch(Developer d, PatchDeveloperRequest r) {
        if (r.name() != null) d.setName(r.name().trim());
        if (r.email() != null) d.setEmail(r.email().trim());
        if (r.phoneNumber() != null) d.setPhoneNumber(r.phoneNumber().trim());
        if (r.bio() != null) d.setBio(r.bio());
        if (r.city() != null) d.setCity(r.city());
        if (r.yearsOfExperience() != null) d.setYearsOfExperience(r.yearsOfExperience().doubleValue());
        if (r.githubUrl() != null) d.setGithubInURL(r.githubUrl());
        if (r.linkedInUrl() != null) d.setLinkedInURL(r.linkedInUrl());
    }

    // entity -> response DTO (call this inside a @Transactional method: it reads lazy collections)
    public DeveloperResponse toResponse(Developer d) {
        Integer years = null;
        if (d.getYearsOfExperience() != null) {
            years = (int) Math.round(d.getYearsOfExperience());
        }
        return new DeveloperResponse(
                d.getId(),
                d.getName(),
                d.getEmail(),
                d.getPhoneNumber(),
                d.getBio(),
                d.getCity(),
                years,
                d.getGithubInURL(),
                d.getLinkedInURL(),
                d.getSkills().stream().map(Skill::getName).toList(),
                d.getOwnedProjects().stream().map(Project::getProjectId).toList(),
                d.getCreatedAt(),
                d.getUpdatedAt()
        );
    }

    private void fillAll(Developer d, String name, String email, String phone, String bio,
                         String city, Integer years, String github, String linkedIn) {
        d.setName(name.trim());
        d.setEmail(email.trim());
        d.setPhoneNumber(phone.trim());
        d.setBio(bio);
        d.setCity(city);
        d.setYearsOfExperience(years == null ? null : years.doubleValue());
        d.setGithubInURL(github);
        d.setLinkedInURL(linkedIn);
    }
}
