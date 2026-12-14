package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final DeveloperMapper developerMapper;
    private final InputAndSkillHelper helper;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            DeveloperMapper developerMapper,
            InputAndSkillHelper helper
    ) {
        this.developerRepository = developerRepository;
        this.developerMapper = developerMapper;
        this.helper = helper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponse> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(developerMapper::toSummaryResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long id) {
        Developer developer = findDeveloperOrThrow(id);
        return developerMapper.toResponse(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperSummaryResponse> getDeveloperBySkill(String skill) {
        String normalizedSkill = helper.requireNonBlank(skill, "skill");
        return developerRepository.getDeveloperBySkill(normalizedSkill).stream()
                .map(developerMapper::toSummaryResponse)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        String name = helper.requireNonBlank(request.getName(), "name");
        String phoneNumber = helper.requireNonBlank(request.getPhoneNumber(), "phoneNumber");
        String email = helper.requireNonBlank(request.getEmail(), "email");
        String bio = helper.requireNonBlank(request.getBio(), "bio");
        validateYearsOfExperience(request.getYearsOfExperience());

        if (developerRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A developer with this email already exists");
        }
        if (developerRepository.existsByPhoneNumber(phoneNumber)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A developer with this phone number already exists");
        }

        Developer developer = new Developer();
        applyFields(
                developer,
                name,
                phoneNumber,
                email,
                bio,
                request.getCity(),
                request.getYearsOfExperience(),
                request.getGithubUrl(),
                request.getLinkedInUrl(),
                request.getSkills()
        );

        Developer saved = developerRepository.save(developer);
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        Developer existing = findDeveloperOrThrow(id);

        String name = helper.requireNonBlank(request.getName(), "name");
        String phoneNumber = helper.requireNonBlank(request.getPhoneNumber(), "phoneNumber");
        String email = helper.requireNonBlank(request.getEmail(), "email");
        String bio = helper.requireNonBlank(request.getBio(), "bio");
        validateYearsOfExperience(request.getYearsOfExperience());

        checkUniqueForUpdate(id, email, phoneNumber);

        applyFields(
                existing,
                name,
                phoneNumber,
                email,
                bio,
                request.getCity(),
                request.getYearsOfExperience(),
                request.getGithubUrl(),
                request.getLinkedInUrl(),
                request.getSkills()
        );

        Developer saved = developerRepository.save(existing);
        return developerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        Developer existing = findDeveloperOrThrow(id);

        if (request.hasName()) {
            existing.setName(helper.requireNonBlank(request.getName(), "name"));
        }
        if (request.hasPhoneNumber()) {
            String phone = helper.requireNonBlank(request.getPhoneNumber(), "phoneNumber");
            if (developerRepository.existsByPhoneNumberAndIdNot(phone, id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "A developer with this phone number already exists");
            }
            existing.setPhoneNumber(phone);
        }
        if (request.hasEmail()) {
            String email = helper.requireNonBlank(request.getEmail(), "email");
            if (developerRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "A developer with this email already exists");
            }
            existing.setEmail(email);
        }
        if (request.hasBio()) {
            existing.setBio(helper.requireNonBlank(request.getBio(), "bio"));
        }
        if (request.hasCity()) {
            existing.setCity(helper.trimToNull(request.getCity()));
        }
        if (request.hasYearsOfExperience()) {
            validateYearsOfExperience(request.getYearsOfExperience());
            existing.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.hasGithubUrl()) {
            existing.setGithubInURL(helper.trimToNull(request.getGithubUrl()));
        }
        if (request.hasLinkedInUrl()) {
            existing.setLinkedInURL(helper.trimToNull(request.getLinkedInUrl()));
        }
        if (request.hasSkills()) {
            existing.setSkills(helper.resolveSkillEntities(request.getSkills()));
        }

        Developer saved = developerRepository.save(existing);
        return developerMapper.toResponse(saved);
    }

    private Developer findDeveloperOrThrow(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with id: " + id
                ));
    }

    private void checkUniqueForUpdate(Long id, String email, String phoneNumber) {
        if (developerRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A developer with this email already exists");
        }
        if (developerRepository.existsByPhoneNumberAndIdNot(phoneNumber, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A developer with this phone number already exists");
        }
    }

    private void validateYearsOfExperience(Double years) {
        if (years != null && years < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "yearsOfExperience cannot be negative");
        }
    }

    private void applyFields(
            Developer developer,
            String name,
            String phoneNumber,
            String email,
            String bio,
            String city,
            Double yearsOfExperience,
            String githubUrl,
            String linkedInUrl,
            List<String> skills
    ) {
        developer.setName(name);
        developer.setPhoneNumber(phoneNumber);
        developer.setEmail(email);
        developer.setBio(bio);
        developer.setCity(helper.trimToNull(city));
        developer.setYearsOfExperience(yearsOfExperience);
        developer.setGithubInURL(helper.trimToNull(githubUrl));
        developer.setLinkedInURL(helper.trimToNull(linkedInUrl));
        developer.setSkills(helper.resolveSkillEntities(skills));
    }
}
