package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Body of PUT /api/v1/developers/{id} (full update).
 * Every editable field is replaced by what is sent here, so name, email,
 * phoneNumber and bio are required. Optional fields that are omitted or null
 * are cleared (skills becomes empty).
 */
public record UpdateDeveloperRequestDTO(
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        List<String> skills,
        String linkedInUrl,
        String githubUrl,
        Double yearsOfExperience
) {
}
