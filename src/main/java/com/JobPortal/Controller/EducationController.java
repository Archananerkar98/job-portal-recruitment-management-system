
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

import com.JobPortal.Entity.Education;
import com.JobPortal.Service.EducationService;

@RestController
@RequestMapping("/educations")
public class EducationController {

    private final EducationService educationService;

    public EducationController(EducationService educationService) {
        this.educationService = educationService;
    }

    // Add Education
    @PostMapping
    public ResponseEntity<Education> addEducation(
            @RequestBody Education education) {

        Education savedEducation =
                educationService.addEducation(education);

        return new ResponseEntity<>(
                savedEducation, HttpStatus.CREATED);
    }

    // Get My Education
    @GetMapping("/my-education")
    public ResponseEntity<List<Education>> getMyEducation() {

        return ResponseEntity.ok(
                educationService.getMyEducation());
    }

    // Update Education
    @PutMapping("/{id}")
    public ResponseEntity<Education> updateEducation(
            @PathVariable Long id,
            @RequestBody Education education) {

        return ResponseEntity.ok(
                educationService.updateEducation(id, education));
    }

    // Delete Education
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEducation(
            @PathVariable Long id) {

        educationService.deleteEducation(id);

        return ResponseEntity.ok(
                "Education deleted successfully");
    }
}
