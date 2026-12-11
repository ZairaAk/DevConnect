package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectStatus;

/**
 * Body of POST /api/v1/projects.
 * title, description and ownerId are required. status defaults to OPEN.
 */
public record CreateProjectRequestDTO(
        String title,
        String description,
        ProjectStatus status,
        Long ownerId
) {
}
