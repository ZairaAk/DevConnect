package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.model.Project;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/** Converts Project entities to response DTOs. Used only by the service layer. */
@Component
public class ProjectMapper {

    public ProjectResponseDTO toResponse(Project p) {
        return new ProjectResponseDTO(
                p.getProjectId(),
                p.getTitle(),
                p.getDescription(),
                p.getStatus(),
                p.getOwner().getDeveloperId(),
                p.getOwner().getName(),
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }

    public List<ProjectResponseDTO> toResponseList(List<Project> projects) {
        List<ProjectResponseDTO> out = new ArrayList<>();
        for (Project p : projects) {
            out.add(toResponse(p));
        }
        return out;
    }
}
