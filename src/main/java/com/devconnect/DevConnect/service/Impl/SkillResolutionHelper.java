package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Shared service helper for resolving Skill IDs via SkillRepository.
 */
@Component
class SkillResolutionHelper {

    private final SkillRepository skillRepository;

    SkillResolutionHelper(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    /**
     * Resolves a list of skill IDs to managed Skill entities in request order (deduplicated).
     * Returns an empty list when skillIds is null or empty.
     * Throws BadRequestException if any ID element is null, and ResourceNotFoundException if missing.
     */
    List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Long> uniqueIds = new LinkedHashSet<>();
        for (Long id : skillIds) {
            if (id == null) {
                throw new BadRequestException("Skill IDs list must not contain null entries");
            }
            uniqueIds.add(id);
        }

        Map<Long, Skill> byId = skillRepository.findAllById(uniqueIds)
                .stream()
                .collect(Collectors.toMap(Skill::getId, Function.identity()));

        List<Skill> resolved = new ArrayList<>(uniqueIds.size());
        for (Long id : uniqueIds) {
            Skill skill = byId.get(id);
            if (skill == null) {
                throw new ResourceNotFoundException("Skill", "id", id);
            }
            resolved.add(skill);
        }
        return resolved;
    }
}
