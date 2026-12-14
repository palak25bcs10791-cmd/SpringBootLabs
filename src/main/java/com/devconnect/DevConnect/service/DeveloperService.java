package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;

import java.util.List;

public interface DeveloperService {

    /* Retrieves all developer profiles */
    List<DeveloperResponse> getAllDevelopers();

    /* Retrieves one developer by ID (404 if missing) */
    DeveloperResponse getDeveloperById(Long id);

    /* Search developers by skill (case-insensitive). Empty list if none match. */
    List<DeveloperResponse> getDeveloperBySkill(String skill);

    /* Create a new developer (409 if email/phone already used) */
    DeveloperResponse createDeveloper(CreateDeveloperRequest request);

    /* PUT: replace the complete developer profile */
    DeveloperResponse replaceDeveloper(Long id, UpdateDeveloperRequest request);

    /* PATCH: update only the fields that were sent */
    DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request);
}
