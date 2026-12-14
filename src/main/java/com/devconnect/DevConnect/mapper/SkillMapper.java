package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.common.SkillResponse;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class SkillMapper {

    public SkillResponse toResponse(Skill skill) {
        if (skill == null) {
            return null;
        }
        return new SkillResponse(skill.getId(), skill.getName(), skill.getCategory());
    }

    public List<SkillResponse> toResponseList(List<Skill> skills) {
        if (skills == null || skills.isEmpty()) {
            return Collections.emptyList();
        }
        return skills.stream()
                .map(this::toResponse)
                .toList();
    }
}
