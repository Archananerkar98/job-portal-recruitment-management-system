
package com.JobPortal.Service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.JobPortal.DTO.AdminDashboardDTO;
import com.JobPortal.Repository.UserRepository;
import com.JobPortal.Repository.CompanyRepository;
import com.JobPortal.Repository.JobRepository;
import com.JobPortal.Repository.JobApplicationRepository;

@Service
public class AdminDashboardService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private JobApplicationRepository jobApplicationRepository;

    public AdminDashboardDTO getDashboardData() {

        long totalUsers = userRepository.count();

        long totalCompanies = companyRepository.count();

        long totalJobs = jobRepository.count();

        long totalApplications = jobApplicationRepository.count();

        return new AdminDashboardDTO(
                totalUsers,
                totalCompanies,
                totalJobs,
                totalApplications
        );
    }
}
