
package com.JobPortal.Service;

import org.springframework.stereotype.Service;

import com.JobPortal.DTO.AdminReportsDTO;
import com.JobPortal.Repository.JobApplicationRepository;

@Service
public class AdminReportsService {

    private final JobApplicationRepository repository;

    public AdminReportsService(JobApplicationRepository repository) {
        this.repository = repository;
    }

    public AdminReportsDTO getApplicationReport() {

        long total = repository.count();

        return new AdminReportsDTO(
                total,
                repository.countByStatusIgnoreCase("APPLIED"),
                repository.countByStatusIgnoreCase("UNDER_REVIEW"),
                repository.countByStatusIgnoreCase("SHORTLISTED"),
                repository.countByStatusIgnoreCase("SELECTED"),
                repository.countByStatusIgnoreCase("REJECTED"),
                repository.countByStatusIgnoreCase("WITHDRAWN")
        );
    }
}
