package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
class InputAndSkillHelper {

    private final SkillRepository skillRepository;

    InputAndSkillHelper(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " is required");
        }
        return value.trim();
    }

    String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    List<String> normalizeSkillNames(List<String> rawSkills) {
        if (rawSkills == null || rawSkills.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, String> uniqueByLower = new LinkedHashMap<>();
        for (String skillName : rawSkills) {
            if (skillName == null) {
                continue;
            }
            String trimmed = skillName.trim();
            if (!trimmed.isEmpty()) {
                uniqueByLower.putIfAbsent(trimmed.toLowerCase(Locale.ROOT), trimmed);
            }
        }
        return new ArrayList<>(uniqueByLower.values());
    }

    List<Skill> resolveSkillEntities(List<String> skillNames) {
        List<String> normalized = normalizeSkillNames(skillNames);
        List<Skill> resolved = new ArrayList<>();
        for (String name : normalized) {
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name)));
            resolved.add(skill);
        }
        return resolved;
    }
}
