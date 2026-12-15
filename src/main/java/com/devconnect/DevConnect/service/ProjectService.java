package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;

public interface ProjectService {

    ProjectResponseDTO createProject(CreateProjectRequestDTO request);

    List<ProjectResponseDTO> getAllProjects();

    ProjectResponseDTO getProjectById(Long projectId);

    ProjectResponseDTO updateProject(Long projectId, UpdateProjectRequestDTO request);

    ProjectResponseDTO patchProject(Long projectId, ProjectPatchRequestDTO request);

    List<ProjectResponseDTO> getProjectsBySkill(String skill);

    List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);
}