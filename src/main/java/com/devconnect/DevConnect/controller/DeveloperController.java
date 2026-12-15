
package com.devconnect.DevConnect.controller;
import com.devconnect.DevConnect.dto.developer.AddSkillRequestDTO;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.service.DeveloperService;

import jakarta.validation.Valid;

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

    @GetMapping
    public ResponseEntity<List<DeveloperResponseDTO>> getAllDevelopers() {
        return ResponseEntity.ok(developerService.getAllDevelopers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> getDeveloperByID(
            @PathVariable Long id) {

        DeveloperResponseDTO response = developerService.getDeveloperByID(id);

        if (response == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponseDTO>> getDevelopersBySkill(
            @RequestParam String skill) {

        return ResponseEntity.ok(
                developerService.getDevelopersBySkill(skill)
        );
    }

    @PostMapping
    public ResponseEntity<DeveloperResponseDTO> addDeveloper(
            @Valid @RequestBody CreateDeveloperRequestDTO request) {

        DeveloperResponseDTO response = developerService.addDeveloper(request);

        if (response == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> replaceDeveloper(
            @PathVariable Long id,
            @Valid @RequestBody CreateDeveloperRequestDTO request) {

        DeveloperResponseDTO response =
                developerService.replaceDeveloper(id, request);

        if (response == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponseDTO> updateDeveloper(
            @PathVariable Long id,
            @Valid @RequestBody DeveloperPatchRequestDTO updatedValues) {

        DeveloperResponseDTO response =
                developerService.updateDeveloper(id, updatedValues);

        if (response == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        return ResponseEntity.ok(response);
    }
    @PostMapping("/{id}/skills")
public ResponseEntity<DeveloperResponseDTO> addSkillToDeveloper(
        @PathVariable Long id,
        @RequestBody AddSkillRequestDTO request) {

    DeveloperResponseDTO response =
            developerService.addSkillToDeveloper(id, request);

    if (response == null) {
        return ResponseEntity.notFound().build();
    }

    return ResponseEntity.ok(response);
}
}
