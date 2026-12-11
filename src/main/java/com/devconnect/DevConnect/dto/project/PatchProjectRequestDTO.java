package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;

/**
 * Body of PATCH /api/v1/projects/{id} (partial update).
 * Every field is optional. A field that is omitted OR sent as an explicit null
 * is left unchanged.
 */
public record PatchProjectRequestDTO(
        String title,
        String description,
        ProjectStatus status,
        Long ownerId
) {
}
