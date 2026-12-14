package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Turns skill NAMES (from a request) into Skill ENTITIES (from the database).
 * If a skill name does not exist yet, it is created. Duplicates/blank names are ignored.
 * Always called from inside a @Transactional service method.
 */
@Component
public class SkillResolver {

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> resolve(List<String> names) {
        List<Skill> result = new ArrayList<>();
        if (names == null) {
            return result;
        }
        Set<String> seen = new HashSet<>();
        for (String raw : names) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String name = raw.trim();
            if (!seen.add(name.toLowerCase())) {
                continue;
            }
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name)));
            result.add(skill);
        }
        return result;
    }
}
