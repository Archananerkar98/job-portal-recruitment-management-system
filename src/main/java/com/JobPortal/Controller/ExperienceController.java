
package com.JobPortal.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.JobPortal.Entity.Experience;
import com.JobPortal.Service.ExperienceService;

@RestController
@RequestMapping("/experiences")
public class ExperienceController {

    private final ExperienceService experienceService;

    public ExperienceController(ExperienceService experienceService) {
        this.experienceService = experienceService;
    }

    // Add Experience
    @PostMapping
    public ResponseEntity<Experience> addExperience(
            @RequestBody Experience experience) {

        Experience savedExperience =
                experienceService.addExperience(experience);

        return new ResponseEntity<>(
                savedExperience, HttpStatus.CREATED);
    }

    // Get My Experiences
    @GetMapping("/my-experiences")
    public ResponseEntity<List<Experience>> getMyExperiences() {

        return ResponseEntity.ok(
                experienceService.getMyExperiences());
    }

    // Update Experience
    @PutMapping("/{id}")
    public ResponseEntity<Experience> updateExperience(
            @PathVariable Long id,
            @RequestBody Experience experience) {

        return ResponseEntity.ok(
                experienceService.updateExperience(id, experience));
    }

    // Delete Experience
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteExperience(
            @PathVariable Long id) {

        experienceService.deleteExperience(id);

        return ResponseEntity.ok(
                "Experience deleted successfully");
    }
}
