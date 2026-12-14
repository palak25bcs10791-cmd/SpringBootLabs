package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final DeveloperMapper developerMapper;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                DeveloperMapper developerMapper,
                                SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.developerMapper = developerMapper;
        this.skillResolver = skillResolver;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        return developerMapper.toResponse(findDeveloperOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Query parameter 'skill' must not be blank");
        }
        return developerRepository.getDeveloperBySkill(skill.trim()).stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        String email = request.email().trim();
        String phone = request.phoneNumber().trim();

        if (developerRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A developer with this email already exists");
        }
        if (developerRepository.existsByPhoneNumber(phone)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A developer with this phone number already exists");
        }

        Developer developer = developerMapper.toEntity(request);
        developer.addSkills(skillResolver.resolve(request.skills()));

        return developerMapper.toResponse(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, UpdateDeveloperRequest request) {
        Developer developer = findDeveloperOrThrow(id);

        checkEmailAndPhoneFree(request.email().trim(), request.phoneNumber().trim(), id);

        // id and createdAt are never touched, so they are preserved
        developerMapper.applyReplace(developer, request);
        replaceSkills(developer, request.skills());
        developer.setUpdatedAt(LocalDateTime.now());

        return developerMapper.toResponse(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        Developer developer = findDeveloperOrThrow(id);

        // Only check duplicates for the values that are actually being changed
        if (request.email() != null
                && developerRepository.existsByEmailAndIdNot(request.email().trim(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Another developer already uses this email");
        }
        if (request.phoneNumber() != null
                && developerRepository.existsByPhoneNumberAndIdNot(request.phoneNumber().trim(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Another developer already uses this phone number");
        }

        developerMapper.applyPatch(developer, request);
        if (request.skills() != null) {          // null = leave skills unchanged
            replaceSkills(developer, request.skills());
        }
        developer.setUpdatedAt(LocalDateTime.now());

        return developerMapper.toResponse(developerRepository.save(developer));
    }

    // ─── helpers ─────────────────────────────────────────────────

    private Developer findDeveloperOrThrow(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found with id " + id));
    }

    private void checkEmailAndPhoneFree(String email, String phone, Long id) {
        if (developerRepository.existsByEmailAndIdNot(email, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Another developer already uses this email");
        }
        if (developerRepository.existsByPhoneNumberAndIdNot(phone, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Another developer already uses this phone number");
        }
    }

    private void replaceSkills(Developer developer, List<String> skillNames) {
        developer.getSkills().clear();
        developer.getSkills().addAll(skillResolver.resolve(skillNames));
    }
}
