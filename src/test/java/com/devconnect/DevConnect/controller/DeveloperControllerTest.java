package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.service.DeveloperService;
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

@WebMvcTest(DeveloperController.class)
class DeveloperControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeveloperService developerService;

    @Test
    void createDeveloper_returns201AndResponseDto() throws Exception {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setId(1L);
        response.setName("Alice");
        response.setEmail("alice@example.com");
        response.setSkills(List.of("Java"));

        when(developerService.createDeveloper(any(CreateDeveloperRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alice",
                                  "email": "alice@example.com",
                                  "phoneNumber": "+919876543210",
                                  "bio": "Backend engineer",
                                  "yearsOfExperience": 4.0,
                                  "skillIds": [1]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.skills[0]").value("Java"));
    }

    @Test
    void createDeveloper_returns409OnConflict() throws Exception {
        when(developerService.createDeveloper(any(CreateDeveloperRequestDTO.class)))
                .thenThrow(new DuplicateResourceException("Duplicate email"));

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alice",
                                  "email": "alice@example.com",
                                  "phoneNumber": "+919876543210",
                                  "bio": "Backend engineer",
                                  "yearsOfExperience": 4.0
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void getDeveloperById_returns404WhenNotFound() throws Exception {
        when(developerService.getDeveloperById(999L))
                .thenThrow(new ResourceNotFoundException("Developer", "id", 999L));

        mockMvc.perform(get("/api/v1/developers/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchDevelopersBySkill_returns200() throws Exception {
        DeveloperResponseDTO dev = new DeveloperResponseDTO();
        dev.setId(1L);
        dev.setName("Alice");
        when(developerService.getDevelopersBySkill("Java")).thenReturn(List.of(dev));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void putDeveloper_returns200() throws Exception {
        DeveloperResponseDTO dev = new DeveloperResponseDTO();
        dev.setId(1L);
        dev.setName("Alice Updated");
        when(developerService.replaceDeveloper(eq(1L), any(UpdateDeveloperRequestDTO.class))).thenReturn(dev);

        mockMvc.perform(put("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Alice Updated",
                                  "email": "alice@example.com",
                                  "phoneNumber": "+919876543210",
                                  "bio": "Senior engineer",
                                  "yearsOfExperience": 5.0
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice Updated"));
    }

    @Test
    void patchDeveloper_distinguishesOmittedFromExplicitNull() throws Exception {
        DeveloperResponseDTO dev = new DeveloperResponseDTO();
        dev.setId(1L);
        dev.setName("Alice");
        when(developerService.updateDeveloper(eq(1L), any(PatchDeveloperRequestDTO.class))).thenReturn(dev);

        mockMvc.perform(patch("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bio": "New bio",
                                  "linkedInUrl": null
                                }
                                """))
                .andExpect(status().isOk());

        ArgumentCaptor<PatchDeveloperRequestDTO> captor = ArgumentCaptor.forClass(PatchDeveloperRequestDTO.class);
        verify(developerService).updateDeveloper(eq(1L), captor.capture());
        PatchDeveloperRequestDTO captured = captor.getValue();
        assertFalse(captured.isNamePresent());
        assertTrue(captured.isBioPresent());
        assertTrue(captured.isLinkedInUrlPresent());
        assertNull(captured.getLinkedInUrl());
    }
}
