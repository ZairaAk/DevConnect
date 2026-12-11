package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    // GET /api/v1/projects  -> 200 with list, 204 if there are none
    @GetMapping
    public ResponseEntity<List<ProjectResponseDTO>> getAllProjects() {
        return listResponse(projectService.getAllProjects());
    }

    // GET /api/v1/projects/{id}  -> 200, or 404 if the id does not exist
    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> getProjectById(@PathVariable Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    // GET /api/v1/projects/search?skill=java  -> 200 with matches, 204 if no match
    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectsBySkill(@RequestParam String skill) {
        return listResponse(projectService.getProjectsBySkill(skill));
    }

    // GET /api/v1/projects/developer/{developerId}  -> 200, 204 if none, 404 if developer is unknown
    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<ProjectResponseDTO>> getProjectsByDeveloperId(@PathVariable Long developerId) {
        return listResponse(projectService.getProjectsByDeveloperId(developerId));
    }

    // POST /api/v1/projects  -> 201, 404 if owner is unknown, 409 on duplicate title for that owner
    @PostMapping
    public ResponseEntity<ProjectResponseDTO> addProject(@RequestBody CreateProjectRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.addProject(request));
    }

    // PUT /api/v1/projects/{id}  -> 200, 404, 409
    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> replaceProject(@PathVariable Long id,
                                                          @RequestBody UpdateProjectRequestDTO request) {
        return ResponseEntity.ok(projectService.replaceProject(id, request));
    }

    // PATCH /api/v1/projects/{id}  -> 200, 404, 409
    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponseDTO> updateProject(@PathVariable Long id,
                                                         @RequestBody PatchProjectRequestDTO request) {
        return ResponseEntity.ok(projectService.updateProject(id, request));
    }

    private ResponseEntity<List<ProjectResponseDTO>> listResponse(List<ProjectResponseDTO> projects) {
        if (projects.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(projects);
    }
}
