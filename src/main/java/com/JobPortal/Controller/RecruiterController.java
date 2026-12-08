package com.JobPortal.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.JobPortal.Entity.Recruiter;
import com.JobPortal.Service.RecruiterService;

@RestController
@RequestMapping("/recruiters")
public class RecruiterController {

    private final RecruiterService recruiterService;

    public RecruiterController(RecruiterService recruiterService) {
        this.recruiterService = recruiterService;
    }

    // Create Recruiter
    @PostMapping
    public ResponseEntity<Recruiter> createRecruiter(
            @RequestBody Recruiter recruiter) {

        Recruiter savedRecruiter =
                recruiterService.createRecruiter(recruiter);

        return new ResponseEntity<>(savedRecruiter, HttpStatus.CREATED);
    }

    // Get All Recruiters
    @GetMapping
    public ResponseEntity<List<Recruiter>> getAllRecruiters() {
        return ResponseEntity.ok(recruiterService.getAllRecruiters());
    }

    // Get Recruiter By ID
    @GetMapping("/{id}")
    public ResponseEntity<Recruiter> getRecruiterById(
            @PathVariable Long id) {

        return ResponseEntity.ok(recruiterService.getRecruiterById(id));
    }

    // Update Recruiter
    @PutMapping("/{id}")
    public ResponseEntity<Recruiter> updateRecruiter(
            @PathVariable Long id,
            @RequestBody Recruiter recruiter) {

        Recruiter updatedRecruiter =
                recruiterService.updateRecruiter(id, recruiter);

        return ResponseEntity.ok(updatedRecruiter);
    }

    // Delete Recruiter
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRecruiter(
            @PathVariable Long id) {

        recruiterService.deleteRecruiter(id);

        return ResponseEntity.ok("Recruiter deleted successfully");
    }
}