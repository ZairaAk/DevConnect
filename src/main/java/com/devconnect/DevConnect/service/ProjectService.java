package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;

public interface ProjectService {

    List<ProjectResponseDTO> getAllProjects();

    /** @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if the id does not exist */
    ProjectResponseDTO getProjectById(Long projectId);

    /** Projects whose owner has the given skill. */
    List<ProjectResponseDTO> getProjectsBySkill(String skill);

    /** Projects owned by the given developer. 404 if the developer does not exist. */
    List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);

    ProjectResponseDTO addProject(CreateProjectRequestDTO request);

    ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO request);

    ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO request);
}
