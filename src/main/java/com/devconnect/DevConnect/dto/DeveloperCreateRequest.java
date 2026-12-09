package com.devconnect.DevConnect.dto;

import java.util.List;

/**
 * Body of POST /api/v1/developers.
 * name, email, phoneNumber and bio are required. skills is a list of skill names.
 * id, createdAt and updatedAt are server-controlled and not accepted.
 */
public record DeveloperCreateRequest(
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
