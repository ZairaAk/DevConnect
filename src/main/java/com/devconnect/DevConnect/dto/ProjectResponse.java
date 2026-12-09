package com.devconnect.DevConnect.dto;

import com.devconnect.DevConnect.model.ProjectStatus;

import java.time.LocalDateTime;

/** Project as returned by the API. The owner is a bounded summary (id + name), not the entity. */
public record ProjectResponse(
        Long id,
        String title,
        String description,
        ProjectStatus status,
        Long ownerId,
        String ownerName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
