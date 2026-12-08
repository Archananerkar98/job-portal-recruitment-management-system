
package com.JobPortal.Service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.JobPortal.DTO.JobSeekerDashboardDTO;
import com.JobPortal.Entity.JobApplication;
import com.JobPortal.Entity.User;
import com.JobPortal.Repository.JobApplicationRepository;
import com.JobPortal.Repository.InterviewRepository;
import com.JobPortal.Repository.UserRepository;

@Service
public class JobSeekerDashboardService {

    private final UserRepository userRepository;
    private final JobApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;

    public JobSeekerDashboardService(
            UserRepository userRepository,
            JobApplicationRepository applicationRepository,
            InterviewRepository interviewRepository) {

        this.userRepository = userRepository;
        this.applicationRepository = applicationRepository;
        this.interviewRepository = interviewRepository;
    }

    public JobSeekerDashboardDTO getDashboard() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Please login");
        }

        User user = userRepository.findByEmail(authentication.getName());

        if (user == null || !"JOB_SEEKER".equals(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Job Seekers can access this dashboard");
        }

        Long userId = user.getId();

        List<JobApplication> applications =
                applicationRepository.findByUserId(userId);

        List<Long> applicationIds = applications.stream()
                .map(JobApplication::getId)
                .collect(Collectors.toList());

        long totalApplications =
                applicationRepository.countByUserId(userId);

        long pendingApplications =
                applicationRepository.countByUserIdAndStatusIgnoreCase(
                        userId, "APPLIED")
                + applicationRepository.countByUserIdAndStatusIgnoreCase(
                        userId, "UNDER_REVIEW");

        long shortlistedApplications =
                applicationRepository.countByUserIdAndStatusIgnoreCase(
                        userId, "SHORTLISTED");

        long selectedApplications =
                applicationRepository.countByUserIdAndStatusIgnoreCase(
                        userId, "SELECTED");

        long scheduledInterviews = applicationIds.isEmpty()
                ? 0
                : interviewRepository.countByApplicationIdInAndStatusIgnoreCase(
                        applicationIds, "SCHEDULED");

        return new JobSeekerDashboardDTO(
                totalApplications,
                pendingApplications,
                shortlistedApplications,
                selectedApplications,
                scheduledInterviews);
    }
}
