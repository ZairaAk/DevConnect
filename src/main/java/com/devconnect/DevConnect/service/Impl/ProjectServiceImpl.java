package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final ProjectMapper projectMapper;

    ProjectServiceImpl(ProjectRepository projectRepository,
                       DeveloperRepository developerRepository,
                       ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectMapper.toResponseList(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        return projectMapper.toResponse(findOrThrow(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            throw new BadRequestException("skill is required");
        }
        return projectMapper.toResponseList(projectRepository.findProjectsByOwnerSkill(skill.trim()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer " + developerId + " not found");
        }
        return projectMapper.toResponseList(projectRepository.findByOwnerDeveloperId(developerId));
    }

    @Override
    public ProjectResponseDTO addProject(CreateProjectRequestDTO request) {
        requireText(request.title(), "title");
        requireText(request.description(), "description");
        if (request.ownerId() == null) {
            throw new BadRequestException("ownerId is required");
        }

        Developer owner = findOwnerOrThrow(request.ownerId());
        assertTitleFree(owner.getDeveloperId(), request.title(), null);

        Project project = new Project();
        project.setTitle(request.title());
        project.setDescription(request.description());
        project.setStatus(request.status() == null ? ProjectStatus.OPEN : request.status());
        project.setOwner(owner);

        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO replaceProject(Long projectId, UpdateProjectRequestDTO request) {
        Project project = findOrThrow(projectId);

        requireText(request.title(), "title");
        requireText(request.description(), "description");
        if (request.status() == null) {
            throw new BadRequestException("status is required");
        }
        if (request.ownerId() == null) {
            throw new BadRequestException("ownerId is required");
        }

        Developer owner = findOwnerOrThrow(request.ownerId());
        assertTitleFree(owner.getDeveloperId(), request.title(), projectId);

        project.setTitle(request.title());
        project.setDescription(request.description());
        project.setStatus(request.status());
        project.setOwner(owner);

        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO request) {
        Project project = findOrThrow(projectId);

        if (request.title() != null) {
            requireText(request.title(), "title");
        }
        if (request.description() != null) {
            requireText(request.description(), "description");
        }

        Developer owner = request.ownerId() == null
                ? project.getOwner()
                : findOwnerOrThrow(request.ownerId());
        String title = request.title() == null ? project.getTitle() : request.title();

        // Re-check the duplicate rule if the title or the owner changes.
        assertTitleFree(owner.getDeveloperId(), title, projectId);

        project.setTitle(title);
        project.setOwner(owner);
        if (request.description() != null) project.setDescription(request.description());
        if (request.status() != null) project.setStatus(request.status());

        return projectMapper.toResponse(projectRepository.save(project));
    }

    // ─── helpers ─────────────────────────────────────────────────────

    private Project findOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project " + projectId + " not found"));
    }

    private Developer findOwnerOrThrow(Long ownerId) {
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner (developer) " + ownerId + " not found"));
    }

    /** Duplicate rule: one owner cannot have two projects with the same title (case-insensitive). */
    private void assertTitleFree(Long ownerId, String title, Long selfProjectId) {
        Project existing = projectRepository.findFirstByOwnerDeveloperIdAndTitleIgnoreCase(ownerId, title);
        if (existing != null && !existing.getProjectId().equals(selfProjectId)) {
            throw new DuplicateResourceException("This developer already owns a project titled '" + title + "'");
        }
    }

    private void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new BadRequestException(field + " is required");
        }
    }
}
