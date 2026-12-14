package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.common.SkillResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.service.DeveloperService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DeveloperController.class)
class DeveloperControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DeveloperService developerService;

    @Test
    void createDeveloperReturnsCreated() throws Exception {
        DeveloperResponse response = buildDeveloperResponse();
        when(developerService.createDeveloper(any())).thenReturn(response);

        String body = """
                {
                  "name": "Aarav Mehta",
                  "phoneNumber": "+919876543210",
                  "email": "aarav@example.com",
                  "bio": "Backend engineer working with Spring Boot",
                  "city": "Bengaluru",
                  "skills": ["Java", "Spring Boot"],
                  "yearsOfExperience": 3.5,
                  "githubUrl": "https://github.com/aarav",
                  "linkedInUrl": "https://linkedin.com/in/aarav"
                }
                """;

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Aarav Mehta"))
                .andExpect(jsonPath("$.skills[0].name").value("Java"));
    }

    @Test
    void createDeveloperDuplicateReturnsConflict() throws Exception {
        when(developerService.createDeveloper(any()))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate email"));

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Aarav\",\"phoneNumber\":\"999\",\"email\":\"a@b.com\",\"bio\":\"Dev\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void getAllDevelopersReturnsList() throws Exception {
        DeveloperSummaryResponse summary = new DeveloperSummaryResponse();
        summary.setId(1L);
        summary.setName("Aarav Mehta");
        summary.setEmail("aarav@example.com");
        summary.setBio("Backend engineer");
        summary.setSkills(List.of(new SkillResponse(1L, "Java", null)));

        when(developerService.getAllDevelopers()).thenReturn(List.of(summary));

        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Aarav Mehta"));
    }

    @Test
    void getDeveloperByIdMissingReturnsNotFound() throws Exception {
        when(developerService.getDeveloperById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));

        mockMvc.perform(get("/api/v1/developers/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchDevelopersBySkillReturnsMatches() throws Exception {
        DeveloperSummaryResponse summary = new DeveloperSummaryResponse();
        summary.setId(1L);
        summary.setName("Aarav Mehta");
        when(developerService.getDeveloperBySkill("Java")).thenReturn(List.of(summary));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Aarav Mehta"));
    }

    @Test
    void replaceDeveloperReturnsUpdated() throws Exception {
        DeveloperResponse response = buildDeveloperResponse();
        when(developerService.replaceDeveloper(eq(1L), any())).thenReturn(response);

        String body = """
                {
                  "name": "Aarav Mehta",
                  "phoneNumber": "+919876543210",
                  "email": "aarav@example.com",
                  "bio": "Updated bio",
                  "city": "Pune",
                  "skills": ["Java"],
                  "yearsOfExperience": 4.0
                }
                """;

        mockMvc.perform(put("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void patchDeveloperTracksOmittedAndExplicitNullFields() throws Exception {
        DeveloperResponse response = buildDeveloperResponse();
        when(developerService.updateDeveloper(eq(1L), any())).thenReturn(response);

        String body = """
                {
                  "bio": "Updated bio only",
                  "city": null
                }
                """;

        mockMvc.perform(patch("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        ArgumentCaptor<PatchDeveloperRequest> captor = ArgumentCaptor.forClass(PatchDeveloperRequest.class);
        verify(developerService).updateDeveloper(eq(1L), captor.capture());

        PatchDeveloperRequest captured = captor.getValue();
        assertTrue(captured.hasBio());
        assertTrue(captured.hasCity());
        assertNull(captured.getCity());
        assertFalse(captured.hasName());
        assertFalse(captured.hasEmail());
        assertFalse(captured.hasSkills());
    }

    private DeveloperResponse buildDeveloperResponse() {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(1L);
        response.setName("Aarav Mehta");
        response.setPhoneNumber("+919876543210");
        response.setEmail("aarav@example.com");
        response.setBio("Backend engineer");
        response.setCity("Bengaluru");
        response.setSkills(List.of(new SkillResponse(1L, "Java", null)));
        response.setYearsOfExperience(3.5);
        response.setOwnedProjectIds(List.of());
        response.setJoinedProjectIds(List.of());
        response.setCreatedAt(LocalDateTime.now());
        return response;
    }
}
