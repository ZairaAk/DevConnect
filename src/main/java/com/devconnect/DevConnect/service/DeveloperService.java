package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.DeveloperCreateRequest;
import com.devconnect.DevConnect.dto.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.DeveloperResponse;
import com.devconnect.DevConnect.dto.DeveloperUpdateRequest;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponse> getAllDevelopers();

    /** @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if the id does not exist */
    DeveloperResponse getDeveloperByID(Long developerId);

    List<DeveloperResponse> getDevelopersBySkill(String skill);

    /** @throws com.devconnect.DevConnect.exception.DuplicateResourceException on duplicate email/phone/urls */
    DeveloperResponse addDeveloper(DeveloperCreateRequest request);

    DeveloperResponse replaceDeveloper(Long developerId, DeveloperUpdateRequest request);

    DeveloperResponse updateDeveloper(Long developerId, DeveloperPatchRequest request);
}
