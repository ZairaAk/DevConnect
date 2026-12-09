package com.devconnect.DevConnect.dto;

import java.time.LocalDateTime;
import java.util.List;

/** Developer as returned by the API. Skills are returned as names, projects are not nested. */
public record DeveloperResponse(
        Long id,
        String name,
        String email,
        String phoneNumber,
        String bio,
        String city,
        List<String> skills,
        String linkedInUrl,
        String githubUrl,
        Double yearsOfExperience,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
