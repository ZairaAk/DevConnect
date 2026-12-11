package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Body of PATCH /api/v1/developers/{id} (partial update).
 * Every field is optional. A field that is omitted OR sent as an explicit null
 * is left unchanged. If skills is sent (even as []), the skill list is replaced.
 */
public record PatchDeveloperRequestDTO(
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
