
package com.JobPortal.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.JobPortal.Entity.JobSeekerProfile;
import com.JobPortal.Service.JobSeekerProfileService;

@RestController
@RequestMapping("/job-seeker-profiles")
public class JobSeekerProfileController {

    private final JobSeekerProfileService profileService;

    public JobSeekerProfileController(
            JobSeekerProfileService profileService) {
        this.profileService = profileService;
    }

 // Create Profile
    @PostMapping
    public ResponseEntity<JobSeekerProfile> createProfile(
            @RequestBody JobSeekerProfile profile) {

        JobSeekerProfile savedProfile =
                profileService.createProfile(profile);

        return new ResponseEntity<>(
                savedProfile, HttpStatus.CREATED);
    }
    
 // Get My Profile
    @GetMapping("/my-profile")
    public ResponseEntity<JobSeekerProfile> getMyProfile() {

        return ResponseEntity.ok(
                profileService.getMyProfile());
    }
    
    // Get All Profiles
    @GetMapping
    public ResponseEntity<List<JobSeekerProfile>> getAllProfiles() {
        return ResponseEntity.ok(
                profileService.getAllProfiles());
    }

    // Get Profile By ID
    @GetMapping("/{id}")
    public ResponseEntity<JobSeekerProfile> getProfileById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                profileService.getProfileById(id));
    }

    // Get Profile By Email
    @GetMapping("/email/{email}")
    public ResponseEntity<JobSeekerProfile> getProfileByEmail(
            @PathVariable String email) {
        return ResponseEntity.ok(
                profileService.getProfileByEmail(email));
    }

    // Update Profile
    @PutMapping("/{id}")
    public ResponseEntity<JobSeekerProfile> updateProfile(
            @PathVariable Long id,
            @RequestBody JobSeekerProfile profile) {
        return ResponseEntity.ok(
                profileService.updateProfile(id, profile));
    }

    // Delete Profile
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProfile(
            @PathVariable Long id) {

        profileService.deleteProfile(id);

        return ResponseEntity.ok(
                "Job Seeker Profile deleted successfully");
    }
}
