
package com.JobPortal.Controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.JobPortal.Entity.Job;
import com.JobPortal.Service.JobService;

@RestController
@RequestMapping("/admin/jobs")
public class AdminJobController {

    private final JobService jobService;

    public AdminJobController(JobService jobService) {
        this.jobService = jobService;
    }

    // Get all pending jobs
    @GetMapping("/pending")
    public ResponseEntity<List<Job>> getPendingJobs() {
        return ResponseEntity.ok(jobService.getPendingJobs());
    }

    // Approve job
    @PutMapping("/{id}/approve")
    public ResponseEntity<Job> approveJob(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.approveJob(id));
    }

    // Reject job
    @PutMapping("/{id}/reject")
    public ResponseEntity<Job> rejectJob(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.rejectJob(id));
    }
}
