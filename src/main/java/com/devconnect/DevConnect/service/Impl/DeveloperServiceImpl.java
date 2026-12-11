package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private static final String DEFAULT_SKILL_CATEGORY = "General";

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final DeveloperMapper developerMapper;

    DeveloperServiceImpl(DeveloperRepository developerRepository,
                         SkillRepository skillRepository,
                         DeveloperMapper developerMapper) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.developerMapper = developerMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerMapper.toResponseList(developerRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        return developerMapper.toResponse(findOrThrow(developerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (isBlank(skill)) {
            throw new BadRequestException("skill is required");
        }
        return developerMapper.toResponseList(developerRepository.findDevelopersBySkill(skill.trim()));
    }

    @Override
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO request) {
        requireText(request.name(), "name");
        requireText(request.email(), "email");
        requireText(request.phoneNumber(), "phoneNumber");
        requireText(request.bio(), "bio");

        assertNoConflict(null, request.email(), request.phoneNumber(),
                request.linkedInUrl(), request.githubUrl());

        Developer developer = new Developer();
        developer.setName(request.name());
        developer.setEmail(request.email());
        developer.setPhoneNumber(request.phoneNumber());
        developer.setBio(request.bio());
        developer.setCity(request.city());
        developer.setLinkedInURL(request.linkedInUrl());
        developer.setGithubInURL(request.githubUrl());
        developer.setYearsOfExperience(request.yearsOfExperience());
        developer.setSkills(resolveSkills(request.skills()));

        return developerMapper.toResponse(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        Developer developer = findOrThrow(developerId);

        requireText(request.name(), "name");
        requireText(request.email(), "email");
        requireText(request.phoneNumber(), "phoneNumber");
        requireText(request.bio(), "bio");

        assertNoConflict(developerId, request.email(), request.phoneNumber(),
                request.linkedInUrl(), request.githubUrl());

        // Full replace of every editable field. id and createdAt are untouched.
        developer.setName(request.name());
        developer.setEmail(request.email());
        developer.setPhoneNumber(request.phoneNumber());
        developer.setBio(request.bio());
        developer.setCity(request.city());
        developer.setLinkedInURL(request.linkedInUrl());
        developer.setGithubInURL(request.githubUrl());
        developer.setYearsOfExperience(request.yearsOfExperience());
        developer.setSkills(resolveSkills(request.skills()));

        return developerMapper.toResponse(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer developer = findOrThrow(developerId);

        // Only fields that were sent (non-null) are checked and applied.
        if (request.name() != null) {
            requireText(request.name(), "name");
        }
        if (request.email() != null) {
            requireText(request.email(), "email");
        }
        if (request.phoneNumber() != null) {
            requireText(request.phoneNumber(), "phoneNumber");
        }
        if (request.bio() != null) {
            requireText(request.bio(), "bio");
        }

        assertNoConflict(developerId, request.email(), request.phoneNumber(),
                request.linkedInUrl(), request.githubUrl());

        if (request.name() != null) developer.setName(request.name());
        if (request.email() != null) developer.setEmail(request.email());
        if (request.phoneNumber() != null) developer.setPhoneNumber(request.phoneNumber());
        if (request.bio() != null) developer.setBio(request.bio());
        if (request.city() != null) developer.setCity(request.city());
        if (request.linkedInUrl() != null) developer.setLinkedInURL(request.linkedInUrl());
        if (request.githubUrl() != null) developer.setGithubInURL(request.githubUrl());
        if (request.yearsOfExperience() != null) developer.setYearsOfExperience(request.yearsOfExperience());
        if (request.skills() != null) developer.setSkills(resolveSkills(request.skills()));

        return developerMapper.toResponse(developerRepository.save(developer));
    }

    // ─── helpers ─────────────────────────────────────────────────────

    private Developer findOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer " + developerId + " not found"));
    }

    /**
     * Turns skill names into Skill entities. Existing skills are reused (case-insensitive),
     * unknown names are created with the category "General". Blank and repeated names are dropped.
     */
    private List<Skill> resolveSkills(List<String> names) {
        List<Skill> result = new ArrayList<>();
        if (names == null) {
            return result;
        }
        Map<String, String> unique = new LinkedHashMap<>();
        for (String name : names) {
            if (!isBlank(name)) {
                unique.putIfAbsent(name.trim().toLowerCase(), name.trim());
            }
        }
        for (String name : unique.values()) {
            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name, DEFAULT_SKILL_CATEGORY)));
            result.add(skill);
        }
        return result;
    }

    /**
     * Duplicate rule: email, phone number, LinkedIn URL and GitHub URL are unique per developer.
     * selfId is the developer being updated (null on create), so a developer never conflicts with itself.
     */
    private void assertNoConflict(Long selfId, String email, String phone, String linkedIn, String github) {
        if (email != null) {
            checkTaken(developerRepository.findByEmail(email), selfId, "email");
        }
        if (phone != null) {
            checkTaken(developerRepository.findByPhoneNumber(phone), selfId, "phoneNumber");
        }
        if (linkedIn != null) {
            checkTaken(developerRepository.findByLinkedInURL(linkedIn), selfId, "linkedInUrl");
        }
        if (github != null) {
            checkTaken(developerRepository.findByGithubInURL(github), selfId, "githubUrl");
        }
    }

    private void checkTaken(Optional<Developer> existing, Long selfId, String field) {
        if (existing.isPresent() && !existing.get().getDeveloperId().equals(selfId)) {
            throw new DuplicateResourceException("A developer with this " + field + " already exists");
        }
    }

    private void requireText(String value, String field) {
        if (isBlank(value)) {
            throw new BadRequestException(field + " is required");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
