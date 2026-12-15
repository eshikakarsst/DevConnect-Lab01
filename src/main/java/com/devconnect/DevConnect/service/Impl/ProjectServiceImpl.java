package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Developer owner = developerRepository.findById(request.getOwnerId()).orElse(null);

        if (owner == null) {
            return null;
        }

        Project project = new Project();
        project.setTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setStatus(request.getStatus() == null ? ProjectStatus.OPEN : request.getStatus());
        project.setOwner(owner);

        return toResponseDTO(projectRepository.save(project));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        return projectRepository.findById(projectId)
                .map(this::toResponseDTO)
                .orElse(null);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, UpdateProjectRequestDTO request) {
        Project project = projectRepository.findById(projectId).orElse(null);

        if (project == null) {
            return null;
        }

        Developer owner = developerRepository.findById(request.getOwnerId()).orElse(null);

        if (owner == null) {
            return null;
        }

        project.setTitle(request.getTitle());
        project.setDescription(request.getDescription());
        project.setStatus(request.getStatus());
        project.setOwner(owner);

        return toResponseDTO(projectRepository.save(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO patchProject(Long projectId, ProjectPatchRequestDTO request) {
        Project project = projectRepository.findById(projectId).orElse(null);

        if (project == null) {
            return null;
        }

        if (request.hasTitle()) {
            requireNonNull(request.getTitle(), "title");
            if (request.getTitle().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "title must not be blank");
            }
            project.setTitle(request.getTitle());
        }

        if (request.hasDescription()) {
            requireNonNull(request.getDescription(), "description");
            if (request.getDescription().isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "description must not be blank");
            }
            project.setDescription(request.getDescription());
        }

        if (request.hasStatus()) {
            requireNonNull(request.getStatus(), "status");
            project.setStatus(request.getStatus());
        }

        if (request.hasOwnerId()) {
            requireNonNull(request.getOwnerId(), "ownerId");
            Developer owner = developerRepository.findById(request.getOwnerId()).orElse(null);

            if (owner == null) {
                return null;
            }

            project.setOwner(owner);
        }

        return toResponseDTO(projectRepository.save(project));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findProjectsBySkill(skill)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        return projectRepository.findByOwner_DeveloperId(developerId)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    private void requireNonNull(Object value, String fieldName) {
        if (value == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, fieldName + " must not be null");
        }
    }

    private ProjectResponseDTO toResponseDTO(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.setId(project.getProjectId());
        response.setTitle(project.getTitle());
        response.setDescription(project.getDescription());
        response.setStatus(project.getStatus());
        response.setOwnerId(project.getOwner().getDeveloperId());
        response.setOwnerName(project.getOwner().getName());
        response.setCreatedAt(project.getCreatedAt());
        response.setUpdatedAt(project.getUpdatedAt());
        return response;
    }
}
