package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.ProjectCreateRequest;
import com.devconnect.DevConnect.dto.ProjectPatchRequest;
import com.devconnect.DevConnect.dto.ProjectResponse;
import com.devconnect.DevConnect.dto.ProjectUpdateRequest;

import java.util.List;

public interface ProjectService {

    List<ProjectResponse> getAllProjects();

    /** @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if the id does not exist */
    ProjectResponse getProjectById(Long projectId);

    /** Projects whose owner has the given skill. */
    List<ProjectResponse> getProjectsBySkill(String skill);

    /** Projects owned by the given developer. 404 if the developer does not exist. */
    List<ProjectResponse> getProjectsByDeveloperId(Long developerId);

    ProjectResponse addProject(ProjectCreateRequest request);

    ProjectResponse replaceProject(Long projectId, ProjectUpdateRequest request);

    ProjectResponse updateProject(Long projectId, ProjectPatchRequest request);
}
