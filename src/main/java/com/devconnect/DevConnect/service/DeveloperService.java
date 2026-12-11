package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponseDTO> getAllDevelopers();

    /** @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if the id does not exist */
    DeveloperResponseDTO getDeveloperByID(Long developerId);

    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    /** @throws com.devconnect.DevConnect.exception.DuplicateResourceException on duplicate email/phone/urls */
    DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO request);

    DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request);

    DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request);
}
