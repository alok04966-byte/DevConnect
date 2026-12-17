package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeveloperServiceImplTest {

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private SkillRepository skillRepository;

    private DeveloperServiceImpl developerService;

    @BeforeEach
    void setUp() {
        SkillResolutionHelper helper = new SkillResolutionHelper(skillRepository);
        developerService = new DeveloperServiceImpl(developerRepository, helper);
    }

    @Test
    void createDeveloper_mapsAllFieldsAndSkills() {
        CreateDeveloperRequestDTO dto = new CreateDeveloperRequestDTO();
        dto.setName("Alice");
        dto.setEmail("alice@example.com");
        dto.setPhoneNumber("+919876543210");
        dto.setBio("Java dev");
        dto.setGithubUrl("https://github.com/alice");
        dto.setLinkedInUrl("https://linkedin.com/in/alice");
        dto.setYearsOfExperience(4.5);
        dto.setSkillIds(List.of(1L));

        Skill java = new Skill("Java", "Backend");
        java.setId(1L);

        when(developerRepository.existsByEmailOrPhoneNumber("alice@example.com", "+919876543210")).thenReturn(false);
        when(skillRepository.findAllById(any())).thenReturn(List.of(java));
        when(developerRepository.saveAndFlush(any(Developer.class))).thenAnswer(inv -> {
            Developer d = inv.getArgument(0);
            d.setDeveloperId(10L);
            return d;
        });

        DeveloperResponseDTO result = developerService.createDeveloper(dto);

        assertEquals(10L, result.getId());
        assertEquals("Alice", result.getName());
        assertEquals(4.5, result.getYearsOfExperience());
        assertEquals(List.of("Java"), result.getSkills());
        assertEquals(0, result.getActiveProjectCount());
    }

    @Test
    void createDeveloper_throwsConflictOnDuplicateEmailOrPhone() {
        CreateDeveloperRequestDTO dto = new CreateDeveloperRequestDTO();
        dto.setName("Alice");
        dto.setEmail("alice@example.com");
        dto.setPhoneNumber("+919876543210");
        dto.setBio("Java dev");
        dto.setYearsOfExperience(2.0);

        when(developerRepository.existsByEmailOrPhoneNumber("alice@example.com", "+919876543210")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> developerService.createDeveloper(dto));
    }

    @Test
    void getDeveloperById_throwsNotFoundWhenMissing() {
        when(developerRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> developerService.getDeveloperById(99L));
    }

    @Test
    void replaceDeveloper_updatesAllMutableFieldsAndPreservesId() {
        Developer existing = new Developer("Old Name", "old@example.com", "+919876543210");
        existing.setDeveloperId(5L);
        existing.setBio("Old bio");
        existing.setYearsOfExperience(1.0);

        UpdateDeveloperRequestDTO dto = new UpdateDeveloperRequestDTO();
        dto.setName("New Name");
        dto.setEmail("new@example.com");
        dto.setPhoneNumber("+919876543211");
        dto.setBio("New bio");
        dto.setYearsOfExperience(6.0);
        dto.setGithubUrl(null);

        when(developerRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(developerRepository.existsByEmailAndDeveloperIdNot("new@example.com", 5L)).thenReturn(false);
        when(developerRepository.existsByPhoneNumberAndDeveloperIdNot("+919876543211", 5L)).thenReturn(false);
        when(developerRepository.saveAndFlush(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        DeveloperResponseDTO updated = developerService.replaceDeveloper(5L, dto);

        assertEquals(5L, updated.getId());
        assertEquals("New Name", updated.getName());
        assertEquals("new@example.com", updated.getEmail());
        assertNull(updated.getGithubUrl());
        assertEquals(6.0, updated.getYearsOfExperience());
    }

    @Test
    void patchDeveloper_preservesOmittedFieldsAndClearsExplicitNullOptionalField() {
        Developer existing = new Developer("Alice", "alice@example.com", "+919876543210");
        existing.setDeveloperId(1L);
        existing.setBio("Original bio");
        existing.setGitHubURL("https://github.com/alice");
        existing.setLinkedInURL("https://linkedin.com/in/alice");
        existing.setYearsOfExperience(4.0);

        PatchDeveloperRequestDTO patch = new PatchDeveloperRequestDTO();
        patch.setBio("Updated bio");
        patch.setLinkedInUrl(null); // explicit null clears optional field

        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(developerRepository.saveAndFlush(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        DeveloperResponseDTO result = developerService.updateDeveloper(1L, patch);

        assertEquals("Alice", result.getName());
        assertEquals("Updated bio", result.getBio());
        assertEquals("https://github.com/alice", result.getGithubUrl());
        assertNull(result.getLinkedinUrl());
        assertEquals(4.0, result.getYearsOfExperience());
    }

    @Test
    void patchDeveloper_rejectsExplicitNullOnRequiredField() {
        Developer existing = new Developer("Alice", "alice@example.com", "+919876543210");
        existing.setDeveloperId(1L);
        existing.setBio("Bio");

        PatchDeveloperRequestDTO patch = new PatchDeveloperRequestDTO();
        patch.setName(null);

        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));

        assertThrows(BadRequestException.class, () -> developerService.updateDeveloper(1L, patch));
    }
}
