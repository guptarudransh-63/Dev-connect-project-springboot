package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.mapper.SkillMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DeveloperServiceImplTest {

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private SkillRepository skillRepository;

    private DeveloperServiceImpl developerService;

    @BeforeEach
    void setUp() {
        DeveloperMapper mapper = new DeveloperMapper(new SkillMapper());
        InputAndSkillHelper helper = new InputAndSkillHelper(skillRepository);
        developerService = new DeveloperServiceImpl(developerRepository, mapper, helper);
    }

    @Test
    void createDeveloperSuccessAndResolvesSkills() {
        CreateDeveloperRequest request = new CreateDeveloperRequest();
        request.setName("Aarav Mehta");
        request.setPhoneNumber("+919876543210");
        request.setEmail("aarav@example.com");
        request.setBio("Java developer");
        request.setCity("Bengaluru");
        request.setSkills(List.of("Java", "java", "Spring Boot"));
        request.setYearsOfExperience(3.0);

        when(developerRepository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(false);
        when(developerRepository.existsByPhoneNumber("+919876543210")).thenReturn(false);
        when(skillRepository.findByNameIgnoreCase("Java")).thenReturn(Optional.of(new Skill("Java")));
        when(skillRepository.findByNameIgnoreCase("Spring Boot")).thenReturn(Optional.empty());
        when(skillRepository.save(any(Skill.class))).thenAnswer(inv -> {
            Skill s = inv.getArgument(0);
            s.setId(2L);
            return s;
        });
        when(developerRepository.save(any(Developer.class))).thenAnswer(inv -> {
            Developer d = inv.getArgument(0);
            d.setId(1L);
            return d;
        });

        DeveloperResponse response = developerService.createDeveloper(request);

        assertEquals(1L, response.getId());
        assertEquals("Aarav Mehta", response.getName());
        assertEquals(2, response.getSkills().size());
    }

    @Test
    void createDeveloperDuplicateEmailThrowsConflict() {
        CreateDeveloperRequest request = new CreateDeveloperRequest();
        request.setName("Aarav");
        request.setPhoneNumber("9999999999");
        request.setEmail("aarav@example.com");
        request.setBio("Bio");

        when(developerRepository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(true);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> developerService.createDeveloper(request)
        );
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void replaceDeveloperPreservesIdAndUpdatesFields() {
        Developer existing = new Developer("Old Name", "old@example.com", "1111111111");
        existing.setId(5L);
        existing.setBio("Old bio");
        existing.setCity("Delhi");

        ReplaceDeveloperRequest request = new ReplaceDeveloperRequest();
        request.setName("New Name");
        request.setPhoneNumber("2222222222");
        request.setEmail("new@example.com");
        request.setBio("New bio");
        request.setCity(null);
        request.setSkills(List.of("Kotlin"));

        when(developerRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(developerRepository.existsByEmailIgnoreCaseAndIdNot("new@example.com", 5L)).thenReturn(false);
        when(developerRepository.existsByPhoneNumberAndIdNot("2222222222", 5L)).thenReturn(false);
        when(skillRepository.findByNameIgnoreCase("Kotlin")).thenReturn(Optional.of(new Skill("Kotlin")));
        when(developerRepository.save(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        DeveloperResponse response = developerService.replaceDeveloper(5L, request);

        assertEquals(5L, response.getId());
        assertEquals("New Name", response.getName());
        assertNull(response.getCity());
        assertEquals(1, response.getSkills().size());
    }

    @Test
    void patchDeveloperKeepsOmittedFieldsAndClearsExplicitNullNullableFields() {
        Developer existing = new Developer("Aarav", "aarav@example.com", "9999999999");
        existing.setId(1L);
        existing.setBio("Original bio");
        existing.setCity("Bengaluru");
        existing.setGithubInURL("https://github.com/aarav");
        existing.setSkills(List.of(new Skill("Java")));

        PatchDeveloperRequest request = new PatchDeveloperRequest();
        request.setBio("Updated bio");
        request.setCity(null);

        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(developerRepository.save(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        DeveloperResponse response = developerService.updateDeveloper(1L, request);

        assertEquals("Aarav", response.getName());
        assertEquals("Updated bio", response.getBio());
        assertNull(response.getCity());
        assertEquals("https://github.com/aarav", response.getGithubUrl());
        assertEquals(1, response.getSkills().size());
    }

    @Test
    void patchDeveloperRejectsExplicitNullOnRequiredField() {
        Developer existing = new Developer("Aarav", "aarav@example.com", "9999999999");
        existing.setId(1L);
        existing.setBio("Bio");

        PatchDeveloperRequest request = new PatchDeveloperRequest();
        request.setName(null);

        when(developerRepository.findById(1L)).thenReturn(Optional.of(existing));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> developerService.updateDeveloper(1L, request)
        );
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void searchDeveloperBySkillReturnsEmptyListWhenNoMatch() {
        when(developerRepository.getDeveloperBySkill("Rust")).thenReturn(List.of());

        List<DeveloperSummaryResponse> results = developerService.getDeveloperBySkill("Rust");
        assertTrue(results.isEmpty());
    }
}
