package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;

/**
 * Body of PUT /api/v1/projects/{id} (full update).
 * All four fields are required and replace the stored values.
 */
public record UpdateProjectRequestDTO(
        String title,
        String description,
        ProjectStatus status,
        Long ownerId
) {
}
