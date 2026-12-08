
package com.JobPortal.Service;

import java.util.List;
import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import com.JobPortal.Entity.Interview;
import com.JobPortal.Entity.JobApplication;
import com.JobPortal.Entity.Job;
import com.JobPortal.Entity.Recruiter;
import com.JobPortal.Entity.User;

import com.JobPortal.Repository.InterviewRepository;
import com.JobPortal.Repository.JobApplicationRepository;
import com.JobPortal.Repository.JobRepository;
import com.JobPortal.Repository.RecruiterRepository;
import com.JobPortal.Repository.UserRepository;

@Service
public class InterviewService {

    @Autowired
    private InterviewRepository interviewRepository;

    @Autowired
    private JobApplicationRepository jobApplicationRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private RecruiterRepository recruiterRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getName())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Please login first");
        }

        User user = userRepository.findByEmail(authentication.getName());

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "User not found");
        }

        return user;
    }

    private boolean canAccessApplication(
            JobApplication application, User user) {

        String role = user.getRole();

        if ("ADMIN".equalsIgnoreCase(role)) {
            return true;
        }

        if ("JOB_SEEKER".equalsIgnoreCase(role)) {

            return application.getUserId() != null &&
                    application.getUserId().equals(user.getId());
        }

        if ("RECRUITER".equalsIgnoreCase(role)) {

            Recruiter recruiter =
                    recruiterRepository.findByEmail(user.getEmail());

            if (recruiter == null || recruiter.getCompany() == null) {
                return false;
            }

            Job job = jobRepository.findById(application.getJobId())
                    .orElse(null);

            if (job == null || job.getCompany() == null) {
                return false;
            }

            return job.getCompany().getId()
                    .equals(recruiter.getCompany().getId());
        }

        return false;
    }

    private void checkManagePermission(Long applicationId) {

        User user = getLoggedInUser();

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            return;
        }

        if (!"RECRUITER".equalsIgnoreCase(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only ADMIN or authorized RECRUITER can manage interviews");
        }

        JobApplication application =
                jobApplicationRepository.findById(applicationId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Application not found"));

        if (!canAccessApplication(application, user)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to manage this interview");
        }
    }

    private void checkViewPermission(Long applicationId) {

        User user = getLoggedInUser();

        JobApplication application =
                jobApplicationRepository.findById(applicationId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Application not found"));

        if (!canAccessApplication(application, user)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to view this interview");
        }
    }

    // Notify the job seeker attached to an application
    private void notifyJobSeeker(
            Long applicationId, String message, String type) {

        JobApplication application =
                jobApplicationRepository.findById(applicationId)
                        .orElse(null);

        if (application != null && application.getUserId() != null) {

            notificationService.createNotification(
                    application.getUserId(),
                    message,
                    type
            );
        }
    }

    // Schedule Interview
    public Interview scheduleInterview(Interview interview) {

        validateInterviewMode(interview.getInterviewMode());
        validateInterviewDate(interview.getInterviewDate());
        validateInterviewTime(interview.getInterviewTime());
        validateApplicationId(interview.getApplicationId());

        checkManagePermission(interview.getApplicationId());

        interview.setStatus("SCHEDULED");

        Interview savedInterview =
                interviewRepository.save(interview);

        notifyJobSeeker(
                savedInterview.getApplicationId(),
                "A new interview has been scheduled for "
                        + savedInterview.getInterviewDate()
                        + " at " + savedInterview.getInterviewTime(),
                "INTERVIEW_SCHEDULED"
        );

        return savedInterview;
    }

    // Get All Interviews
    public List<Interview> getAllInterviews() {

        User user = getLoggedInUser();

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            return interviewRepository.findAll();
        }

        return interviewRepository.findAll()
                .stream()
                .filter(interview -> {

                    JobApplication application =
                            jobApplicationRepository
                                    .findById(interview.getApplicationId())
                                    .orElse(null);

                    return application != null &&
                            canAccessApplication(application, user);
                })
                .toList();
    }

    // Get Interview By ID
    public Interview getInterviewById(Long id) {

        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Interview not found"));

        checkViewPermission(interview.getApplicationId());

        return interview;
    }

    // Get Interviews By Application ID
    public List<Interview> getInterviewsByApplicationId(
            Long applicationId) {

        checkViewPermission(applicationId);

        return interviewRepository.findByApplicationId(applicationId);
    }

    // Update Interview
    public Interview updateInterview(
            Long id, Interview updatedInterview) {

        Interview existingInterview = getInterviewById(id);

        checkManagePermission(existingInterview.getApplicationId());

        if ("CANCELLED".equalsIgnoreCase(existingInterview.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot update a cancelled interview");
        }

        if ("COMPLETED".equalsIgnoreCase(existingInterview.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot update a completed interview");
        }

        validateInterviewMode(updatedInterview.getInterviewMode());
        validateInterviewDate(updatedInterview.getInterviewDate());
        validateInterviewTime(updatedInterview.getInterviewTime());
        validateApplicationId(updatedInterview.getApplicationId());

        checkManagePermission(updatedInterview.getApplicationId());

        existingInterview.setApplicationId(
                updatedInterview.getApplicationId());

        existingInterview.setInterviewDate(
                updatedInterview.getInterviewDate());

        existingInterview.setInterviewTime(
                updatedInterview.getInterviewTime());

        existingInterview.setInterviewMode(
                updatedInterview.getInterviewMode());

        existingInterview.setInterviewLocation(
                updatedInterview.getInterviewLocation());

        existingInterview.setMeetingLink(
                updatedInterview.getMeetingLink());

        existingInterview.setRemarks(
                updatedInterview.getRemarks());

        Interview savedInterview =
                interviewRepository.save(existingInterview);

        notifyJobSeeker(
                savedInterview.getApplicationId(),
                "Your interview details have been updated. New date: "
                        + savedInterview.getInterviewDate()
                        + " at " + savedInterview.getInterviewTime(),
                "INTERVIEW_UPDATED"
        );

        return savedInterview;
    }

    // Cancel Interview
    public Interview cancelInterview(Long id) {

        Interview interview = getInterviewById(id);

        checkManagePermission(interview.getApplicationId());

        if ("CANCELLED".equalsIgnoreCase(interview.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Interview has already been cancelled");
        }

        if ("COMPLETED".equalsIgnoreCase(interview.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot cancel a completed interview");
        }

        interview.setStatus("CANCELLED");

        Interview savedInterview =
                interviewRepository.save(interview);

        notifyJobSeeker(
                savedInterview.getApplicationId(),
                "Your interview scheduled for "
                        + savedInterview.getInterviewDate()
                        + " has been cancelled.",
                "INTERVIEW_CANCELLED"
        );

        return savedInterview;
    }

    // Update Interview Status
    public Interview updateInterviewStatus(Long id, String status) {

        Interview interview = getInterviewById(id);

        checkManagePermission(interview.getApplicationId());

        if ("CANCELLED".equalsIgnoreCase(interview.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot update a cancelled interview");
        }

        if ("COMPLETED".equalsIgnoreCase(interview.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot update a completed interview");
        }

        if (status == null ||
                (!status.equalsIgnoreCase("COMPLETED") &&
                 !status.equalsIgnoreCase("SCHEDULED"))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid interview status");
        }

        interview.setStatus(status.toUpperCase());

        return interviewRepository.save(interview);
    }

    private void validateInterviewMode(String interviewMode) {

        if (interviewMode == null ||
                (!interviewMode.equalsIgnoreCase("ONLINE") &&
                 !interviewMode.equalsIgnoreCase("OFFLINE"))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Interview mode must be ONLINE or OFFLINE");
        }
    }

    private void validateInterviewDate(LocalDate interviewDate) {

        if (interviewDate == null ||
                interviewDate.isBefore(LocalDate.now())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Interview date cannot be in the past");
        }
    }

    private void validateInterviewTime(LocalTime interviewTime) {

        if (interviewTime == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Interview time is required");
        }
    }

    private void validateApplicationId(Long applicationId) {

        if (applicationId == null ||
                !jobApplicationRepository.existsById(applicationId)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid Application ID");
        }
    }
}
