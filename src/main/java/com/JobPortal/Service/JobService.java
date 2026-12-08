
package com.JobPortal.Service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.JobPortal.Repository.RecruiterRepository;
import com.JobPortal.Entity.Company;
import com.JobPortal.Repository.CompanyRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.JobPortal.Repository.JobApplicationRepository;
import org.springframework.stereotype.Service;
import com.JobPortal.Exception.ResourceNotFoundException;
import com.JobPortal.Entity.Job;
import com.JobPortal.Repository.JobRepository;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final CompanyRepository companyRepository;
    private final RecruiterRepository recruiterRepository;

    public JobService(
            JobRepository jobRepository,
            JobApplicationRepository jobApplicationRepository,
            CompanyRepository companyRepository,
            RecruiterRepository recruiterRepository) {

        this.jobRepository = jobRepository;
        this.jobApplicationRepository = jobApplicationRepository;
        this.companyRepository = companyRepository;
        this.recruiterRepository = recruiterRepository;
    }

    private Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    private boolean hasRole(String role) {
        Authentication authentication = getAuthentication();

        return authentication != null &&
                authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_" + role));
    }

    public Job createJob(Job job) {

        boolean isRecruiter = hasRole("RECRUITER");

        if (isRecruiter) {

            Long companyId = getLoggedInRecruiterCompanyId();

            Company company = companyRepository.findById(companyId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Company not found with ID: " + companyId));

            job.setCompany(company);
            job.setCompanyName(company.getCompanyName());

            // Recruiter jobs require Admin approval
            job.setStatus("PENDING_APPROVAL");

        } else if (job.getCompany() != null) {

            Long companyId = job.getCompany().getId();

            Company company = companyRepository.findById(companyId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Company not found with ID: " + companyId));

            job.setCompany(company);
            job.setCompanyName(company.getCompanyName());

            if (job.getStatus() == null || job.getStatus().isBlank()) {
                job.setStatus("ACTIVE");
            }

        } else if (job.getStatus() == null || job.getStatus().isBlank()) {
            job.setStatus("ACTIVE");
        }

        return jobRepository.save(job);
    }

    public List<Job> getAllJobs() {

        // Admin can see all jobs
        if (hasRole("ADMIN")) {
            return jobRepository.findAll();
        }

        // Public users and Job Seekers see approved jobs only
        if (hasRole("JOB_SEEKER") || !hasRole("RECRUITER")) {
            return jobRepository.findByStatusIgnoreCase("ACTIVE");
        }

        // Recruiters can see jobs for management
        return jobRepository.findAll();
    }

    public Job getJobById(Long id) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Job not found with ID: " + id));

        if (!hasRole("ADMIN") && !hasRole("RECRUITER")
                && !"ACTIVE".equalsIgnoreCase(job.getStatus())) {

            throw new ResourceNotFoundException(
                    "Job not found with ID: " + id);
        }

        return job;
    }

    public List<Job> searchByTitle(String title) {
        return jobRepository
                .findByTitleContainingIgnoreCaseAndStatusIgnoreCase(
                        title, "ACTIVE");
    }

    public List<Job> searchByLocation(String location) {
        return jobRepository
                .findByLocationIgnoreCaseAndStatusIgnoreCase(
                        location, "ACTIVE");
    }

    public List<Job> searchJobs(
            String title,
            String location,
            String employmentType,
            Double minSalary,
            Double maxSalary) {

        if (minSalary != null && maxSalary != null
                && minSalary > maxSalary) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum salary cannot be greater than maximum salary");
        }

        return jobRepository.searchJobs(
                title,
                location,
                employmentType,
                minSalary,
                maxSalary);
    }

    public Job updateJob(Long id, Job updatedJob) {

        Job existingJob = jobRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Job not found with ID: " + id));

        boolean isRecruiter = hasRole("RECRUITER");

        if (isRecruiter) {

            Long recruiterCompanyId = getLoggedInRecruiterCompanyId();

            if (existingJob.getCompany() == null ||
                    !recruiterCompanyId.equals(
                            existingJob.getCompany().getId())) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You cannot update jobs from another company");
            }
        }

        existingJob.setTitle(updatedJob.getTitle());
        existingJob.setDescription(updatedJob.getDescription());
        existingJob.setLocation(updatedJob.getLocation());
        existingJob.setEmploymentType(updatedJob.getEmploymentType());
        existingJob.setExperience(updatedJob.getExperience());
        existingJob.setSalary(updatedJob.getSalary());

        if (!isRecruiter && updatedJob.getCompany() != null) {

            Long companyId = updatedJob.getCompany().getId();

            Company company = companyRepository.findById(companyId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Company not found with ID: " + companyId));

            existingJob.setCompany(company);
            existingJob.setCompanyName(company.getCompanyName());
        }

        // Only Admin can change job approval status
        if (!isRecruiter && updatedJob.getStatus() != null) {
            existingJob.setStatus(updatedJob.getStatus());
        }

        return jobRepository.save(existingJob);
    }

    private Long getLoggedInRecruiterCompanyId() {

        Authentication authentication = getAuthentication();

        String email = authentication.getName();

        var recruiter = recruiterRepository.findByEmail(email);

        if (recruiter == null || recruiter.getCompany() == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Recruiter is not linked to any company");
        }

        return recruiter.getCompany().getId();
    }

    public void deleteJob(Long id) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Job not found with ID: " + id));

        boolean isRecruiter = hasRole("RECRUITER");

        if (isRecruiter) {

            Long recruiterCompanyId = getLoggedInRecruiterCompanyId();

            if (job.getCompany() == null ||
                    !recruiterCompanyId.equals(job.getCompany().getId())) {

                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You cannot delete jobs from another company");
            }
        }

        if (jobApplicationRepository.existsByJobId(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete job because applications exist");
        }

        jobRepository.delete(job);
    }
    

    // Get all jobs waiting for Admin approval
    public List<Job> getPendingJobs() {
        return jobRepository.findByStatusIgnoreCase("PENDING_APPROVAL");
    }

    // Admin approves a job
    public Job approveJob(Long id) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Job not found with ID: " + id));

        if (!"PENDING_APPROVAL".equalsIgnoreCase(job.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only pending jobs can be approved");
        }

        job.setStatus("ACTIVE");

        return jobRepository.save(job);
    }

    // Admin rejects a job
    public Job rejectJob(Long id) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Job not found with ID: " + id));

        if (!"PENDING_APPROVAL".equalsIgnoreCase(job.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only pending jobs can be rejected");
        }

        job.setStatus("REJECTED");

        return jobRepository.save(job);
    }

}
