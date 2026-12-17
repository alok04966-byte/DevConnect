package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @Test
    void createProject_returns201() throws Exception {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.setId(10L);
        response.setProjectTitle("DevConnect");
        response.setOwner(new DeveloperSummaryDTO(1L, "Alice", "alice@example.com"));

        when(projectService.createProject(any(CreateProjectRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "DevConnect",
                                  "description": "API project",
                                  "ownerId": 1,
                                  "techStackSkillIds": [1, 2]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.owner.id").value(1));
    }

    @Test
    void getProjectsByDeveloperId_returns200And404WhenMissing() throws Exception {
        ProjectResponseDTO p = new ProjectResponseDTO();
        p.setId(10L);
        p.setProjectTitle("DevConnect");
        when(projectService.getProjectsByDeveloperId(1L)).thenReturn(List.of(p));
        when(projectService.getProjectsByDeveloperId(999L))
                .thenThrow(new ResourceNotFoundException("Developer", "id", 999L));

        mockMvc.perform(get("/api/v1/projects/developers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10));

        mockMvc.perform(get("/api/v1/projects/developers/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void putProject_returns200() throws Exception {
        ProjectResponseDTO p = new ProjectResponseDTO();
        p.setId(10L);
        p.setProjectTitle("Updated");
        when(projectService.replaceProject(eq(10L), any(UpdateProjectRequestDTO.class))).thenReturn(p);

        mockMvc.perform(put("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "Updated",
                                  "description": "Updated desc",
                                  "ownerId": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectTitle").value("Updated"));
    }

    @Test
    void patchProject_tracksPresenceCorrectly() throws Exception {
        ProjectResponseDTO p = new ProjectResponseDTO();
        p.setId(10L);
        when(projectService.updateProject(eq(10L), any(PatchProjectRequestDTO.class))).thenReturn(p);

        mockMvc.perform(patch("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "Patched",
                                  "githubUrl": null
                                }
                                """))
                .andExpect(status().isOk());

        ArgumentCaptor<PatchProjectRequestDTO> captor = ArgumentCaptor.forClass(PatchProjectRequestDTO.class);
        verify(projectService).updateProject(eq(10L), captor.capture());
        PatchProjectRequestDTO captured = captor.getValue();
        assertFalse(captured.isProjectTitlePresent());
        assertTrue(captured.isDescriptionPresent());
        assertTrue(captured.isGithubUrlPresent());
        assertNull(captured.getGithubUrl());
    }
}
