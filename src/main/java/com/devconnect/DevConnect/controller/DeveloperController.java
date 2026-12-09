package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.DeveloperCreateRequest;
import com.devconnect.DevConnect.dto.DeveloperPatchRequest;
import com.devconnect.DevConnect.dto.DeveloperResponse;
import com.devconnect.DevConnect.dto.DeveloperUpdateRequest;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    // GET /api/v1/developers  -> 200 with list, 204 if there are none
    @GetMapping
    public ResponseEntity<List<DeveloperResponse>> getAllDevelopers() {
        List<DeveloperResponse> developers = developerService.getAllDevelopers();

        if (developers.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(developers);
    }

    // GET /api/v1/developers/{id}  -> 200, or 404 if the id does not exist
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponse> getDeveloperByID(@PathVariable Long id) {
        return ResponseEntity.ok(developerService.getDeveloperByID(id));
    }

    // GET /api/v1/developers/search?skill=java  -> 200 with matches, 204 if no match
    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponse>> getDevelopersBySkill(@RequestParam String skill) {
        List<DeveloperResponse> developers = developerService.getDevelopersBySkill(skill);

        if (developers.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(developers);
    }

    // POST /api/v1/developers  -> 201, or 409 on duplicate email/phone
    @PostMapping
    public ResponseEntity<DeveloperResponse> addDeveloper(@RequestBody DeveloperCreateRequest request) {
        DeveloperResponse created = developerService.addDeveloper(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // PUT /api/v1/developers/{id}  -> 200, 404 if missing, 409 on duplicate
    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponse> replaceDeveloper(@PathVariable Long id,
                                                              @RequestBody DeveloperUpdateRequest request) {
        return ResponseEntity.ok(developerService.replaceDeveloper(id, request));
    }

    // PATCH /api/v1/developers/{id}  -> 200, 404 if missing, 409 on duplicate
    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponse> updateDeveloper(@PathVariable Long id,
                                                             @RequestBody DeveloperPatchRequest request) {
        return ResponseEntity.ok(developerService.updateDeveloper(id, request));
    }
}
