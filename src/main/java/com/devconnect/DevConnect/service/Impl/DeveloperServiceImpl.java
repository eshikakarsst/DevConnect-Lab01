package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.AddSkillRequestDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    private boolean emailTakenByOther(String email, Long developerId) {
        return developerRepository.findByEmail(email)
                .map(d -> !d.getDeveloperId().equals(developerId))
                .orElse(false);
    }

    private boolean phoneTakenByOther(String phone, Long developerId) {
        return developerRepository.findByPhoneNumber(phone)
                .map(d -> !d.getDeveloperId().equals(developerId))
                .orElse(false);
    }

    private boolean githubUrlTakenByOther(String githubUrl, Long developerId) {
        return githubUrl != null && developerRepository.findByGithubInURL(githubUrl)
                .map(d -> !d.getDeveloperId().equals(developerId))
                .orElse(false);
    }

    private boolean linkedInUrlTakenByOther(String linkedInUrl, Long developerId) {
        return linkedInUrl != null && developerRepository.findByLinkedInURL(linkedInUrl)
                .map(d -> !d.getDeveloperId().equals(developerId))
                .orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperByID(Long developerId) {
        return developerRepository.findById(developerId)
                .map(this::toResponseDTO)
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.findDevelopersBySkill(skill).stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {

        if (developerRepository.existsByEmailOrPhoneNumber(
                requestDTO.getEmail(), requestDTO.getPhoneNumber())
                || githubUrlTakenByOther(requestDTO.getGitHubUrl(), null)
                || linkedInUrlTakenByOther(requestDTO.getLinkedInUrl(), null)) {
            return null;
        }

        Developer developer = new Developer();

        developer.setName(requestDTO.getName());
        developer.setEmail(requestDTO.getEmail());
        developer.setPhoneNumber(requestDTO.getPhoneNumber());
        developer.setBio(requestDTO.getBio());
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience());
        developer.setGithubInURL(requestDTO.getGitHubUrl());
        developer.setLinkedInURL(requestDTO.getLinkedInUrl());

        return toResponseDTO(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(
            Long developerId, CreateDeveloperRequestDTO requestDTO) {

        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found"));

        if (emailTakenByOther(requestDTO.getEmail(), developerId)
                || phoneTakenByOther(requestDTO.getPhoneNumber(), developerId)
                || githubUrlTakenByOther(requestDTO.getGitHubUrl(), developerId)
                || linkedInUrlTakenByOther(requestDTO.getLinkedInUrl(), developerId)) {
            return null;
        }

        developer.setName(requestDTO.getName());
        developer.setEmail(requestDTO.getEmail());
        developer.setPhoneNumber(requestDTO.getPhoneNumber());
        developer.setBio(requestDTO.getBio());
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience());
        developer.setGithubInURL(requestDTO.getGitHubUrl());
        developer.setLinkedInURL(requestDTO.getLinkedInUrl());

        return toResponseDTO(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(
            Long developerId, DeveloperPatchRequestDTO updatedValues) {

        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Developer not found"));

        if (updatedValues.hasName()) {
            developer.setName(requireValue(updatedValues.getName(), "name"));
        }

        if (updatedValues.hasEmail()) {
            String email = requireValue(updatedValues.getEmail(), "email");
            if (emailTakenByOther(email, developerId)) {
                return null;
            }
            developer.setEmail(email);
        }

        if (updatedValues.hasPhoneNumber()) {
            String phone = requireValue(updatedValues.getPhoneNumber(), "phoneNumber");
            if (phoneTakenByOther(phone, developerId)) {
                return null;
            }
            developer.setPhoneNumber(phone);
        }

        if (updatedValues.hasBio()) {
            developer.setBio(requireValue(updatedValues.getBio(), "bio"));
        }

        if (updatedValues.hasYearsOfExperience()) {
            developer.setYearsOfExperience(updatedValues.getYearsOfExperience());
        }

        if (updatedValues.hasGitHubUrl()) {
            if (githubUrlTakenByOther(updatedValues.getGitHubUrl(), developerId)) {
                return null;
            }
            developer.setGithubInURL(updatedValues.getGitHubUrl());
        }

        if (updatedValues.hasLinkedInUrl()) {
            if (linkedInUrlTakenByOther(updatedValues.getLinkedInUrl(), developerId)) {
                return null;
            }
            developer.setLinkedInURL(updatedValues.getLinkedInUrl());
        }

        if (updatedValues.hasCity()) {
            developer.setCity(updatedValues.getCity());
        }

        return toResponseDTO(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addSkillToDeveloper(
            Long developerId, AddSkillRequestDTO requestDTO) {

        // Find the developer
        Developer developer = developerRepository.findById(developerId)
                .orElse(null);

        if (developer == null) {
            return null;
        }

        // Find an existing skill or create a new one
        Skill skill = skillRepository.findByNameIgnoreCase(requestDTO.getName())
                .orElseGet(() -> skillRepository.save(
                        new Skill(requestDTO.getName(), requestDTO.getCategory())
                ));

        // Avoid adding the same skill twice
        boolean alreadyExists = developer.getSkills() != null
                && developer.getSkills().stream()
                .anyMatch(s -> s.getName().equalsIgnoreCase(requestDTO.getName()));

        if (!alreadyExists) {
            developer.addSkill(skill);
        }

        // Save the updated developer
        return toResponseDTO(developerRepository.save(developer));
    }

    private String requireValue(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, fieldName + " must not be null or blank");
        }
        return value;
    }

    private DeveloperResponseDTO toResponseDTO(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setId(developer.getDeveloperId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setBio(developer.getBio());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGithubInURL());
        response.setLinkedinUrl(developer.getLinkedInURL());
        response.setSkills(developer.getSkills() == null
                ? List.of()
                : developer.getSkills().stream()
                        .map(Skill::getName)
                        .sorted()
                        .collect(Collectors.toList()));
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }
}
