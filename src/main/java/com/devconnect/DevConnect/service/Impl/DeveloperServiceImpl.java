package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository,
                                SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAllByOrderByDeveloperIdAsc()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = findDeveloper(developerId);
        return toResponseDTO(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        String normalizedSkill = requireSkill(skill);
        return developerRepository.findDevelopersBySkill(normalizedSkill)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO requestDTO) {
        String name = normalizeRequired(requestDTO.getName());
        String email = normalizeRequired(requestDTO.getEmail());
        String phoneNumber = normalizeRequired(requestDTO.getPhoneNumber());
        String bio = normalizeRequired(requestDTO.getBio());
        String githubUrl = normalizeOptional(requestDTO.getGithubUrl());
        String linkedInUrl = normalizeOptional(requestDTO.getLinkedInUrl());

        validateUniqueFields(email, phoneNumber, githubUrl, linkedInUrl, null);

        Developer developer = new Developer();
        developer.setName(name);
        developer.setEmail(email);
        developer.setPhoneNumber(phoneNumber);
        developer.setBio(bio);
        developer.setCity(normalizeOptional(requestDTO.getCity()));
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience());
        developer.setGithubUrl(githubUrl);
        developer.setLinkedInUrl(linkedInUrl);
        developer.setSkills(resolveSkills(requestDTO.getSkillIds()));

        Developer saved = developerRepository.saveAndFlush(developer);
        return toResponseDTO(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId,
                                                 UpdateDeveloperRequestDTO requestDTO) {
        Developer developer = findDeveloper(developerId);

        String name = normalizeRequired(requestDTO.getName());
        String email = normalizeRequired(requestDTO.getEmail());
        String phoneNumber = normalizeRequired(requestDTO.getPhoneNumber());
        String bio = normalizeRequired(requestDTO.getBio());
        String githubUrl = normalizeOptional(requestDTO.getGithubUrl());
        String linkedInUrl = normalizeOptional(requestDTO.getLinkedInUrl());

        validateUniqueFields(email, phoneNumber, githubUrl, linkedInUrl, developerId);

        developer.setName(name);
        developer.setEmail(email);
        developer.setPhoneNumber(phoneNumber);
        developer.setBio(bio);
        // PUT replaces the whole resource: omitted optional values are cleared.
        developer.setCity(normalizeOptional(requestDTO.getCity()));
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience());
        developer.setGithubUrl(githubUrl);
        developer.setLinkedInUrl(linkedInUrl);
        developer.setSkills(resolveSkills(requestDTO.getSkillIds()));

        Developer saved = developerRepository.saveAndFlush(developer);
        return toResponseDTO(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId,
                                                PatchDeveloperRequestDTO requestDTO) {
        Developer developer = findDeveloper(developerId);

        if (requestDTO.isNameProvided()) {
            developer.setName(requireProvidedText("name", requestDTO.getName()));
        }

        if (requestDTO.isEmailProvided()) {
            String email = requireProvidedText("email", requestDTO.getEmail());
            if (developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId)) {
                throw new DuplicateResourceException(
                        "Another developer already uses email '" + email + "'");
            }
            developer.setEmail(email);
        }

        if (requestDTO.isPhoneNumberProvided()) {
            String phoneNumber = requireProvidedText("phoneNumber", requestDTO.getPhoneNumber());
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
                throw new DuplicateResourceException(
                        "Another developer already uses phone number '" + phoneNumber + "'");
            }
            developer.setPhoneNumber(phoneNumber);
        }

        if (requestDTO.isBioProvided()) {
            developer.setBio(requireProvidedText("bio", requestDTO.getBio()));
        }

        if (requestDTO.isYearsOfExperienceProvided()) {
            if (requestDTO.getYearsOfExperience() == null) {
                throw new IllegalArgumentException(
                        "yearsOfExperience must not be null in a PATCH request");
            }
            developer.setYearsOfExperience(requestDTO.getYearsOfExperience());
        }

        if (requestDTO.isCityProvided()) {
            developer.setCity(normalizeOptional(requestDTO.getCity()));
        }

        if (requestDTO.isGithubUrlProvided()) {
            String githubUrl = normalizeOptional(requestDTO.getGithubUrl());
            if (githubUrl != null
                    && developerRepository.existsByGithubUrlIgnoreCaseAndDeveloperIdNot(githubUrl, developerId)) {
                throw new DuplicateResourceException(
                        "Another developer already uses GitHub profile '" + githubUrl + "'");
            }
            developer.setGithubUrl(githubUrl);
        }

        if (requestDTO.isLinkedInUrlProvided()) {
            String linkedInUrl = normalizeOptional(requestDTO.getLinkedInUrl());
            if (linkedInUrl != null
                    && developerRepository.existsByLinkedInUrlIgnoreCaseAndDeveloperIdNot(linkedInUrl, developerId)) {
                throw new DuplicateResourceException(
                        "Another developer already uses LinkedIn profile '" + linkedInUrl + "'");
            }
            developer.setLinkedInUrl(linkedInUrl);
        }

        if (requestDTO.isSkillIdsProvided()) {
            // Explicit null or [] both clear the skills collection.
            developer.setSkills(resolveSkills(requestDTO.getSkillIds()));
        }

        Developer saved = developerRepository.saveAndFlush(developer);
        return toResponseDTO(saved);
    }

    // ─── Helpers ─────────────────────────────────────────────────

    private Developer findDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Developer with id " + developerId + " was not found"));
    }

    private void validateUniqueFields(String email, String phoneNumber,
                                      String githubUrl, String linkedInUrl,
                                      Long currentDeveloperId) {
        if (currentDeveloperId == null) {
            if (developerRepository.existsByEmailIgnoreCase(email)) {
                throw new DuplicateResourceException(
                        "A developer with email '" + email + "' already exists");
            }
            if (developerRepository.existsByPhoneNumber(phoneNumber)) {
                throw new DuplicateResourceException(
                        "A developer with phone number '" + phoneNumber + "' already exists");
            }
            if (githubUrl != null && developerRepository.existsByGithubUrlIgnoreCase(githubUrl)) {
                throw new DuplicateResourceException(
                        "A developer with GitHub profile '" + githubUrl + "' already exists");
            }
            if (linkedInUrl != null && developerRepository.existsByLinkedInUrlIgnoreCase(linkedInUrl)) {
                throw new DuplicateResourceException(
                        "A developer with LinkedIn profile '" + linkedInUrl + "' already exists");
            }
        } else {
            if (developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, currentDeveloperId)) {
                throw new DuplicateResourceException(
                        "Another developer already uses email '" + email + "'");
            }
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, currentDeveloperId)) {
                throw new DuplicateResourceException(
                        "Another developer already uses phone number '" + phoneNumber + "'");
            }
            if (githubUrl != null
                    && developerRepository.existsByGithubUrlIgnoreCaseAndDeveloperIdNot(githubUrl, currentDeveloperId)) {
                throw new DuplicateResourceException(
                        "Another developer already uses GitHub profile '" + githubUrl + "'");
            }
            if (linkedInUrl != null
                    && developerRepository.existsByLinkedInUrlIgnoreCaseAndDeveloperIdNot(linkedInUrl, currentDeveloperId)) {
                throw new DuplicateResourceException(
                        "Another developer already uses LinkedIn profile '" + linkedInUrl + "'");
            }
        }
    }

    /**
     * Loads skills by ID and fails fast when one ID does not exist.
     */
    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Long> uniqueIds = new LinkedHashSet<>(skillIds);
        if (uniqueIds.contains(null)) {
            throw new IllegalArgumentException("skillIds must not contain null");
        }
        if (uniqueIds.stream().anyMatch(id -> id <= 0)) {
            throw new IllegalArgumentException("skillIds must contain positive numbers only");
        }

        List<Skill> skills = new ArrayList<>(skillRepository.findAllById(uniqueIds));
        if (skills.size() != uniqueIds.size()) {
            Set<Long> foundIds = skills.stream().map(Skill::getSkillId).collect(java.util.stream.Collectors.toSet());
            List<Long> missingIds = uniqueIds.stream()
                    .filter(id -> !foundIds.contains(id))
                    .toList();
            throw new IllegalArgumentException("Unknown skill id(s): " + missingIds);
        }

        skills.sort(Comparator.comparing(Skill::getSkillId));
        return skills;
    }

    private String normalizeRequired(String value) {
        return value == null ? null : value.trim();
    }

    private String normalizeOptional(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String requireProvidedText(String fieldName, String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " must not be null or blank in a PATCH request");
        }
        return value.trim();
    }

    private String requireSkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new IllegalArgumentException("Query parameter 'skill' must not be blank");
        }
        return skill.trim();
    }

    private DeveloperResponseDTO toResponseDTO(Developer developer) {
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.setDeveloperId(developer.getDeveloperId());
        dto.setName(developer.getName());
        dto.setEmail(developer.getEmail());
        dto.setPhoneNumber(developer.getPhoneNumber());
        dto.setBio(developer.getBio());
        dto.setCity(developer.getCity());
        dto.setYearsOfExperience(developer.getYearsOfExperience());
        dto.setGithubUrl(developer.getGithubUrl());
        dto.setLinkedInUrl(developer.getLinkedInUrl());
        dto.setCreatedAt(developer.getCreatedAt());
        dto.setUpdatedAt(developer.getUpdatedAt());

        List<Skill> skills = developer.getSkills() == null ? List.of() : developer.getSkills();
        dto.setSkills(skills.stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(Skill::getSkillId))
                .map(this::toSkillResponseDTO)
                .toList());

        return dto;
    }

    private SkillResponseDTO toSkillResponseDTO(Skill skill) {
        return new SkillResponseDTO(skill.getSkillId(), skill.getName(), skill.getCategory());
    }
}
