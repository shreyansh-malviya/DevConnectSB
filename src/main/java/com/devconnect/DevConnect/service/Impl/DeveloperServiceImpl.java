package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional
    public List<DeveloperResponseDTO> getAllDevelopers() {
        List<Developer> allDevelopers = developerRepository.findAll();

        List<DeveloperResponseDTO> result = new ArrayList<>();
        for (Developer developer : allDevelopers) {
            result.add(toResponseDTO(developer));
        }
        return result;
    }

    @Override
    @Transactional
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        // Fixed: getReferenceById returns a lazy proxy that throws
        // EntityNotFoundException only when you touch a field, which made the
        // not-found path fragile. findById + orElse(null) checks existence
        // up front instead.
        Developer developer = developerRepository.findById(developerId).orElse(null);
        if (developer == null) {
            return null;
        }
        return toResponseDTO(developer);
    }

    @Override
    @Transactional
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        List<Developer> developersWithSkill = developerRepository.findDevelopersBySkill(skill);

        List<DeveloperResponseDTO> result = new ArrayList<>();
        for (Developer developer : developersWithSkill) {
            result.add(toResponseDTO(developer));
        }
        return result;
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        // Duplicate check on email/phone, done BEFORE constructing the entity
        // (the starter referenced the new entity's getters here before the
        // entity variable was even declared, which did not compile).
        if (developerRepository.findByEmailOrPhoneNumber(requestDTO.getEmail(), requestDTO.getPhoneNumber())
                .isPresent()) {
            return null;
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(requestDTO.getName());
        newDeveloper.setEmail(requestDTO.getEmail());
        newDeveloper.setPhoneNumber(requestDTO.getPhoneNumber());
        newDeveloper.setBio(requestDTO.getBio());
        newDeveloper.setYearsOfExperience(
                requestDTO.getYearsOfExperience() == null ? null : requestDTO.getYearsOfExperience().doubleValue());
        newDeveloper.setGithubInURL(requestDTO.getGitHubUrl());
        newDeveloper.setLinkedInURL(requestDTO.getLinkedInUrl());

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return toResponseDTO(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO requestDTO) {
        Developer developer = developerRepository.findById(developerId).orElse(null);
        if (developer == null) {
            return null;
        }

        // PUT = full replace. UpdateDeveloperRequestDTO requires every
        // business field (see its @NotBlank/@NotNull), so every field here is
        // unconditionally overwritten -- unlike PATCH, there is no "leave
        // unchanged" case.
        developer.setName(requestDTO.getName());
        developer.setEmail(requestDTO.getEmail());
        developer.setPhoneNumber(requestDTO.getPhoneNumber());
        developer.setBio(requestDTO.getBio());
        developer.setCity(requestDTO.getCity());
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience());
        developer.setLinkedInURL(requestDTO.getLinkedInUrl());
        developer.setGithubInURL(requestDTO.getGithubUrl());
        developer.setSkills(resolveSkills(requestDTO.getSkills()));

        Developer saved = developerRepository.save(developer);
        return toResponseDTO(saved);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        Developer developer = developerRepository.findById(developerId).orElse(null);
        if (developer == null) {
            return null;
        }

        // PATCH = partial merge. Per PatchDeveloperRequestDTO's documented
        // contract: null (omitted or explicit) leaves the field unchanged;
        // city is the one field where "" is a distinguishable "clear" signal.
        if (requestDTO.getName() != null) {
            developer.setName(requestDTO.getName());
        }
        if (requestDTO.getEmail() != null) {
            developer.setEmail(requestDTO.getEmail());
        }
        if (requestDTO.getPhoneNumber() != null) {
            developer.setPhoneNumber(requestDTO.getPhoneNumber());
        }
        if (requestDTO.getBio() != null) {
            developer.setBio(requestDTO.getBio());
        }
        if (requestDTO.getCity() != null) {
            developer.setCity(requestDTO.getCity().isEmpty() ? null : requestDTO.getCity());
        }
        if (requestDTO.getSkills() != null) {
            developer.setSkills(resolveSkills(requestDTO.getSkills()));
        }
        if (requestDTO.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(requestDTO.getYearsOfExperience());
        }
        if (requestDTO.getLinkedInUrl() != null) {
            developer.setLinkedInURL(requestDTO.getLinkedInUrl());
        }
        if (requestDTO.getGithubUrl() != null) {
            developer.setGithubInURL(requestDTO.getGithubUrl());
        }

        Developer saved = developerRepository.save(developer);
        return toResponseDTO(saved);
    }

    // ─── Mapping helpers (entity <-> DTO; kept private to this service) ───

    private DeveloperResponseDTO toResponseDTO(Developer developer) {
        DeveloperResponseDTO dto = new DeveloperResponseDTO();
        dto.setDeveloperId(developer.getDeveloperId());
        dto.setName(developer.getName());
        dto.setEmail(developer.getEmail());
        dto.setPhoneNumber(developer.getPhoneNumber());
        dto.setBio(developer.getBio());
        dto.setCity(developer.getCity());
        dto.setSkills(toSkillNames(developer.getSkills()));
        dto.setLinkedInUrl(developer.getLinkedInURL());
        dto.setGithubUrl(developer.getGithubInURL());
        dto.setYearsOfExperience(developer.getYearsOfExperience());
        dto.setCreatedAt(developer.getCreatedAt());
        dto.setUpdatedAt(developer.getUpdatedAt());
        return dto;
    }

    private List<String> toSkillNames(List<Skill> skills) {
        List<String> names = new ArrayList<>();
        if (skills == null) {
            return names;
        }
        for (Skill skill : skills) {
            names.add(skill.getName());
        }
        return names;
    }

    /**
     * Resolves plain skill-name strings (the shape every Developer DTO uses)
     * to persisted Skill entities, creating a new row (category "General")
     * the first time a given name is seen. Lookup is case-insensitive so
     * "Java" and "java" resolve to the same Skill.
     */
    private List<Skill> resolveSkills(List<String> skillNames) {
        List<Skill> resolved = new ArrayList<>();
        if (skillNames == null) {
            return resolved;
        }
        for (String rawName : skillNames) {
            if (rawName == null || rawName.isBlank()) {
                continue;
            }
            String trimmed = rawName.trim();
            Skill skill = skillRepository.findByNameIgnoreCase(trimmed)
                    .orElseGet(() -> skillRepository.save(new Skill(trimmed, "General")));
            resolved.add(skill);
        }
        return resolved;
    }
}
