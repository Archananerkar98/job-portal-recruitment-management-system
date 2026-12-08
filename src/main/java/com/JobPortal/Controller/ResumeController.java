
package com.JobPortal.Controller;

import java.io.IOException;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

import com.JobPortal.DTO.ResumeUploadResponse;
import com.JobPortal.Entity.JobSeekerProfile;

import com.JobPortal.Service.JobSeekerProfileService;
import com.JobPortal.Service.ResumeService;

@RestController
@RequestMapping("/resume")
public class ResumeController {

    private final ResumeService resumeService;
    private final JobSeekerProfileService profileService;

    public ResumeController(
            ResumeService resumeService,
            JobSeekerProfileService profileService) {

        this.resumeService = resumeService;
        this.profileService = profileService;
    }

    // Upload and Replace Resume
    @PostMapping("/upload")
    public ResponseEntity<ResumeUploadResponse> uploadResume(
            @RequestParam("file") MultipartFile file,
            @RequestParam("profileId") Long profileId) throws IOException {

        JobSeekerProfile profile =
                profileService.getProfileForResumeUpload(profileId);

        String oldFileName = profile.getResumeFileName();

        String newFileName = resumeService.uploadResume(file);

        try {
            profileService.updateResumeFileName(
                    profileId, newFileName);

        } catch (RuntimeException e) {

            try {
                resumeService.deleteResume(newFileName);
            } catch (IOException cleanupException) {
                e.addSuppressed(cleanupException);
            }

            throw e;
        }

        // Delete old resume after successful replacement
        if (oldFileName != null &&
                !oldFileName.isBlank() &&
                !oldFileName.equals(newFileName)) {

            resumeService.deleteResume(oldFileName);
        }

        ResumeUploadResponse response =
                new ResumeUploadResponse(
                        "Resume updated successfully",
                        newFileName);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Download own resume (Job Seeker) or any resume (Admin)
    @GetMapping("/download/{fileName}")
    public ResponseEntity<Resource> downloadResume(
            @PathVariable String fileName) throws IOException {

        profileService.getProfileForResumeDownload(fileName);

        Resource resource =
                resumeService.downloadResume(fileName);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileName + "\"")
                .body(resource);
    }

    // Download applicant resume (Recruiter/Admin)
    @GetMapping("/download/application/{applicationId}")
    public ResponseEntity<Resource> downloadApplicationResume(
            @PathVariable Long applicationId) throws IOException {

        JobSeekerProfile profile =
                profileService.getProfileForApplicationResumeDownload(
                        applicationId);

        String fileName = profile.getResumeFileName();

        Resource resource =
                resumeService.downloadResume(fileName);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileName + "\"")
                .body(resource);
    }
}
