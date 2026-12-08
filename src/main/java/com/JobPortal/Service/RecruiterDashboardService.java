
package com.JobPortal.Service;

import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.JobPortal.DTO.RecruiterDashboardDTO;
import com.JobPortal.Entity.Recruiter;
import com.JobPortal.Repository.RecruiterRepository;
import com.JobPortal.Repository.JobRepository;
import com.JobPortal.Repository.JobApplicationRepository;

@Service
public class RecruiterDashboardService {

    private final RecruiterRepository recruiterRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository applicationRepository;

    public RecruiterDashboardService(
            RecruiterRepository recruiterRepository,
            JobRepository jobRepository,
            JobApplicationRepository applicationRepository) {

        this.recruiterRepository = recruiterRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
    }

    public RecruiterDashboardDTO getDashboard() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please login");
        }

        Recruiter recruiter =
                recruiterRepository.findByEmail(authentication.getName());

        if (recruiter == null || recruiter.getCompany() == null) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Recruiter is not linked to any company");
        }

        Long companyId = recruiter.getCompany().getId();

        long totalJobs = jobRepository.countByCompany_Id(companyId);

        long activeJobs =
                jobRepository.countByCompany_IdAndStatusIgnoreCase(
                        companyId, "ACTIVE");

        long totalApplications =
                applicationRepository.countApplicationsByCompany(companyId);

        long pendingApplications =
                applicationRepository.countPendingApplicationsByCompany(companyId);

        long shortlistedCandidates =
                applicationRepository.countShortlistedByCompany(companyId);

        return new RecruiterDashboardDTO(
                totalJobs,
                activeJobs,
                totalApplications,
                pendingApplications,
                shortlistedCandidates);
    }
}
