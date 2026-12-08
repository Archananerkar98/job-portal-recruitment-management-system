
package com.JobPortal.Service;

import java.util.Set;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.JobPortal.Entity.User;
import com.JobPortal.Entity.Job;
import com.JobPortal.Entity.Recruiter;
import com.JobPortal.Entity.JobApplication;

import com.JobPortal.Repository.UserRepository;
import com.JobPortal.Repository.JobRepository;
import com.JobPortal.Repository.RecruiterRepository;
import com.JobPortal.Repository.JobApplicationRepository;

import com.JobPortal.Exception.ResourceNotFoundException;
import com.JobPortal.Exception.DuplicateApplicationException;

@Service
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final RecruiterRepository recruiterRepository;
    private final NotificationService notificationService;

    public JobApplicationService(
            JobApplicationRepository applicationRepository,
            UserRepository userRepository,
            JobRepository jobRepository,
            RecruiterRepository recruiterRepository,
            NotificationService notificationService) {

        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.recruiterRepository = recruiterRepository;
        this.notificationService = notificationService;
    }

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Please login");
        }

        User user = userRepository.findByEmail(authentication.getName());

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "User not found");
        }

        return user;
    }

    private void verifyJobOwnership(Long jobId) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Please login");
        }

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return;
        }

        boolean isRecruiter = authentication.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_RECRUITER"));

        if (!isRecruiter) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Recruiters and Admins can access job applications");
        }

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Job not found with ID: " + jobId));

        Recruiter recruiter =
                recruiterRepository.findByEmail(authentication.getName());

        if (recruiter == null || recruiter.getCompany() == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Recruiter is not linked to any company");
        }

        if (job.getCompany() == null ||
                !recruiter.getCompany().getId()
                        .equals(job.getCompany().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot access applications from another company");
        }
    }

    // Notify recruiters belonging to the job's company
    private void notifyRecruiters(Job job, String message) {

        if (job == null || job.getCompany() == null) {
            return;
        }

        List<Recruiter> recruiters = recruiterRepository.findAll();

        for (Recruiter recruiter : recruiters) {

            if (recruiter.getCompany() == null ||
                    !job.getCompany().getId()
                            .equals(recruiter.getCompany().getId())) {
                continue;
            }

            User recruiterUser =
                    userRepository.findByEmail(recruiter.getEmail());

            if (recruiterUser != null) {
                notificationService.createNotification(
                        recruiterUser.getId(),
                        message,
                        "NEW_APPLICATION"
                );
            }
        }
    }

    // Apply for a job
    public JobApplication applyForJob(JobApplication application) {

        User currentUser = getLoggedInUser();

        if (!"JOB_SEEKER".equals(currentUser.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Job Seekers can apply for jobs");
        }

        application.setUserId(currentUser.getId());

        boolean alreadyApplied =
                applicationRepository
                        .existsByJobIdAndUserIdAndStatusNotIgnoreCase(
                                application.getJobId(),
                                currentUser.getId(),
                                "WITHDRAWN");

        if (alreadyApplied) {
            throw new DuplicateApplicationException(
                    "You have already applied for this job");
        }

        Job job = jobRepository.findById(application.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Job not found with ID: " + application.getJobId()));

        application.setStatus("APPLIED");

        JobApplication savedApplication =
                applicationRepository.save(application);

        notifyRecruiters(
                job,
                "New application received for " + job.getTitle()
                        + " from " + currentUser.getName()
        );

        return savedApplication;
    }

    public List<JobApplication> getApplicationsByUser(Long userId) {

        User currentUser = getLoggedInUser();

        if (!"ADMIN".equals(currentUser.getRole()) &&
                !currentUser.getId().equals(userId)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only view your own applications");
        }

        return applicationRepository.findByUserId(userId);
    }

    public List<JobApplication> getApplicationsByJob(Long jobId) {

        verifyJobOwnership(jobId);

        return applicationRepository.findByJobId(jobId);
    }

    public List<JobApplication> getAllApplications() {
        return applicationRepository.findAll();
    }

    public JobApplication getApplicationById(Long applicationId) {

        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Application not found with ID: " + applicationId));
    }

    public JobApplication getApplicationForResumeDownload(
            Long applicationId) {

        JobApplication application =
                applicationRepository.findById(applicationId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Application not found with ID: " + applicationId));

        verifyJobOwnership(application.getJobId());

        if (application.getResumeFileName() == null ||
                application.getResumeFileName().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Resume not found for this application");
        }

        return application;
    }

    // Update application status and notify job seeker
    public JobApplication updateApplicationStatus(
            Long applicationId, String status) {

        Set<String> allowedStatuses = Set.of(
                "APPLIED",
                "UNDER_REVIEW",
                "SHORTLISTED",
                "INTERVIEW_SCHEDULED",
                "SELECTED",
                "REJECTED"
        );

        if (status == null ||
                !allowedStatuses.contains(status.toUpperCase())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid application status");
        }

        JobApplication application =
                applicationRepository.findById(applicationId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Application not found with ID: " + applicationId));

        verifyJobOwnership(application.getJobId());

        if ("WITHDRAWN".equalsIgnoreCase(application.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot update a withdrawn application");
        }

        String newStatus = status.toUpperCase();
        String oldStatus = application.getStatus();

        application.setStatus(newStatus);

        JobApplication savedApplication =
                applicationRepository.save(application);

        if (application.getUserId() != null &&
                !newStatus.equalsIgnoreCase(
                        oldStatus == null ? "" : oldStatus)) {

            Job job = jobRepository.findById(application.getJobId())
                    .orElse(null);

            String jobTitle = job != null
                    ? job.getTitle() : "your job application";

            notificationService.createNotification(
                    application.getUserId(),
                    "Your application status for " + jobTitle
                            + " has been updated to " + newStatus,
                    "APPLICATION_STATUS"
            );
        }

        return savedApplication;
    }

    // Withdraw job application
    public JobApplication withdrawApplication(Long applicationId) {

        User currentUser = getLoggedInUser();

        if (!"JOB_SEEKER".equals(currentUser.getRole()) &&
                !"ADMIN".equals(currentUser.getRole())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Job Seekers can withdraw applications");
        }

        JobApplication application =
                applicationRepository.findById(applicationId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Application not found with ID: " + applicationId));

        if (!"ADMIN".equals(currentUser.getRole()) &&
                !currentUser.getId().equals(application.getUserId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only withdraw your own applications");
        }

        if (!"APPLIED".equalsIgnoreCase(application.getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only APPLIED applications can be withdrawn");
        }

        application.setStatus("WITHDRAWN");

        return applicationRepository.save(application);
    }
}
