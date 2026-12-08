
package com.JobPortal.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.JobPortal.Entity.JobApplication;
import com.JobPortal.Service.JobApplicationService;

@RestController
@RequestMapping("/applications")
public class JobApplicationController {

    private final JobApplicationService applicationService;

    public JobApplicationController(JobApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    // Apply for a job
    @PostMapping
    public ResponseEntity<JobApplication> applyForJob(
            @RequestBody JobApplication application) {

        JobApplication savedApplication =
                applicationService.applyForJob(application);

        return new ResponseEntity<>(savedApplication, HttpStatus.CREATED);
    }

    // Get all applications (Admin)
    @GetMapping
    public ResponseEntity<List<JobApplication>> getAllApplications() {
        return ResponseEntity.ok(applicationService.getAllApplications());
    }

    // Get application by ID (Admin)
    @GetMapping("/{applicationId}")
    public ResponseEntity<JobApplication> getApplicationById(
            @PathVariable Long applicationId) {

        return ResponseEntity.ok(
                applicationService.getApplicationById(applicationId));
    }

    // Get applications by user ID
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<JobApplication>> getApplicationsByUser(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                applicationService.getApplicationsByUser(userId));
    }

    // Get applicants by job ID
    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<JobApplication>> getApplicationsByJob(
            @PathVariable Long jobId) {

        return ResponseEntity.ok(
                applicationService.getApplicationsByJob(jobId));
    }

    // Update application status
    @PutMapping("/{applicationId}/status")
    public ResponseEntity<JobApplication> updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestParam String status) {

        JobApplication updatedApplication =
                applicationService.updateApplicationStatus(applicationId, status);

        return ResponseEntity.ok(updatedApplication);
    }

    // Withdraw job application
    @PutMapping("/{applicationId}/withdraw")
    public ResponseEntity<JobApplication> withdrawApplication(
            @PathVariable Long applicationId) {

        JobApplication withdrawnApplication =
                applicationService.withdrawApplication(applicationId);

        return ResponseEntity.ok(withdrawnApplication);
    }
}
