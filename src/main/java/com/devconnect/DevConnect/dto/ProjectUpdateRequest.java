package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.ProjectStatus;

/**
 * Body of PUT /api/v1/projects/{id} (full update).
 * All four fields are required and replace the stored values.
 */
public record ProjectUpdateRequest(
        String title,
        String description,
        ProjectStatus status,
        Long ownerId
) {
}
