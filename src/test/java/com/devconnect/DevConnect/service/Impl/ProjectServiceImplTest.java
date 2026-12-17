package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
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
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private SkillRepository skillRepository;

    private ProjectServiceImpl projectService;

    @BeforeEach
    void setUp() {
        SkillResolutionHelper helper = new SkillResolutionHelper(skillRepository);
        projectService = new ProjectServiceImpl(projectRepository, developerRepository, helper);
    }

    @Test
    void createProject_resolvesOwnerSkillsAndMembers() {
        Developer owner = new Developer("Alice", "alice@example.com", "+919876543210");
        owner.setDeveloperId(1L);
        Developer contributor = new Developer("Bob", "bob@example.com", "+919876543211");
        contributor.setDeveloperId(2L);
        Skill spring = new Skill("Spring Boot", "Backend");
        spring.setId(2L);

        CreateProjectRequestDTO dto = new CreateProjectRequestDTO();
        dto.setProjectTitle("DevConnect");
        dto.setDescription("Collaboration hub");
        dto.setOwnerId(1L);
        dto.setGithubUrl("https://github.com/alice/devconnect");
        dto.setTechStackSkillIds(List.of(2L));
        dto.setMembers(List.of(new ProjectMemberRequestDTO(2L, ProjectMemberRole.CONTRIBUTOR)));

        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(developerRepository.findById(2L)).thenReturn(Optional.of(contributor));
        when(projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperId("DevConnect", 1L)).thenReturn(false);
        when(skillRepository.findAllById(any())).thenReturn(List.of(spring));
        when(projectRepository.saveAndFlush(any(Project.class))).thenAnswer(inv -> {
            Project p = inv.getArgument(0);
            p.setProjectId(100L);
            return p;
        });

        ProjectResponseDTO result = projectService.createProject(dto);

        assertEquals(100L, result.getId());
        assertEquals("DevConnect", result.getProjectTitle());
        assertEquals(1L, result.getOwner().getId());
        assertEquals(List.of("Spring Boot"), result.getTechStack());
        assertEquals(2, result.getMembers().size());
    }

    @Test
    void createProject_throwsConflictWhenOwnerHasSameTitle() {
        Developer owner = new Developer("Alice", "alice@example.com", "+919876543210");
        owner.setDeveloperId(1L);

        CreateProjectRequestDTO dto = new CreateProjectRequestDTO();
        dto.setProjectTitle("DevConnect");
        dto.setDescription("Duplicate");
        dto.setOwnerId(1L);

        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperId("DevConnect", 1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> projectService.createProject(dto));
    }

    @Test
    void getProjectsByDeveloperId_throwsNotFoundWhenDeveloperMissing() {
        when(developerRepository.existsById(999L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> projectService.getProjectsByDeveloperId(999L));
    }

    @Test
    void replaceProject_updatesAllFieldsAndClearsOptionalFields() {
        Developer owner = new Developer("Alice", "alice@example.com", "+919876543210");
        owner.setDeveloperId(1L);
        Project existing = new Project();
        existing.setProjectId(10L);
        existing.setProjectTitle("Old Title");
        existing.setDescription("Old Desc");
        existing.setOwner(owner);
        existing.setGithubUrl("https://github.com/old");

        UpdateProjectRequestDTO dto = new UpdateProjectRequestDTO();
        dto.setProjectTitle("New Title");
        dto.setDescription("New Desc");
        dto.setOwnerId(1L);
        dto.setGithubUrl(null);

        when(projectRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot("New Title", 1L, 10L))
                .thenReturn(false);
        when(projectRepository.saveAndFlush(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjectResponseDTO updated = projectService.replaceProject(10L, dto);

        assertEquals(10L, updated.getId());
        assertEquals("New Title", updated.getProjectTitle());
        assertEquals("New Desc", updated.getDescription());
        assertNull(updated.getGithubUrl());
    }

    @Test
    void patchProject_preservesUntouchedFieldsAndClearsExplicitNullGithubUrl() {
        Developer owner = new Developer("Alice", "alice@example.com", "+919876543210");
        owner.setDeveloperId(1L);
        Project existing = new Project();
        existing.setProjectId(10L);
        existing.setProjectTitle("DevConnect");
        existing.setDescription("Original");
        existing.setOwner(owner);
        existing.setGithubUrl("https://github.com/alice/devconnect");

        PatchProjectRequestDTO patch = new PatchProjectRequestDTO();
        patch.setDescription("Patched");
        patch.setGithubUrl(null);

        when(projectRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(projectRepository.saveAndFlush(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjectResponseDTO updated = projectService.updateProject(10L, patch);

        assertEquals("DevConnect", updated.getProjectTitle());
        assertEquals("Patched", updated.getDescription());
        assertNull(updated.getGithubUrl());
        assertEquals(1L, updated.getOwner().getId());
    }

    @Test
    void patchProject_rejectsExplicitNullOwnerId() {
        Developer owner = new Developer("Alice", "alice@example.com", "+919876543210");
        owner.setDeveloperId(1L);
        Project existing = new Project();
        existing.setProjectId(10L);
        existing.setProjectTitle("DevConnect");
        existing.setDescription("Original");
        existing.setOwner(owner);

        PatchProjectRequestDTO patch = new PatchProjectRequestDTO();
        patch.setOwnerId(null);

        when(projectRepository.findById(10L)).thenReturn(Optional.of(existing));

        assertThrows(BadRequestException.class, () -> projectService.updateProject(10L, patch));
    }
}
