
package com.JobPortal.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.JobPortal.Entity.Company;
import com.JobPortal.Entity.Recruiter;
import com.JobPortal.Exception.ResourceNotFoundException;
import com.JobPortal.Repository.CompanyRepository;
import com.JobPortal.Repository.RecruiterRepository;

@Service
public class RecruiterService {

    private final RecruiterRepository recruiterRepository;
    private final CompanyRepository companyRepository;

    public RecruiterService(
            RecruiterRepository recruiterRepository,
            CompanyRepository companyRepository) {

        this.recruiterRepository = recruiterRepository;
        this.companyRepository = companyRepository;
    }

    // Create Recruiter
    public Recruiter createRecruiter(Recruiter recruiter) {

        if (recruiterRepository.existsByEmail(recruiter.getEmail())) {
            throw new RuntimeException("Recruiter email already exists");
        }

        if (recruiter.getCompany() != null) {

            Long companyId = recruiter.getCompany().getId();

            Company company = companyRepository.findById(companyId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Company not found with ID: " + companyId));

            recruiter.setCompany(company);
        }

        return recruiterRepository.save(recruiter);
    }

    // Get All Recruiters
    public List<Recruiter> getAllRecruiters() {
        return recruiterRepository.findAll();
    }

    // Get Recruiter By ID
    public Recruiter getRecruiterById(Long id) {

        return recruiterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Recruiter not found with ID: " + id));
    }

    // Update Recruiter
    public Recruiter updateRecruiter(Long id, Recruiter updatedRecruiter) {

        Recruiter recruiter = getRecruiterById(id);

        // Check duplicate email only if email is changed
        if (!recruiter.getEmail().equalsIgnoreCase(updatedRecruiter.getEmail())
                && recruiterRepository.existsByEmail(updatedRecruiter.getEmail())) {

            throw new RuntimeException("Recruiter email already exists");
        }

        recruiter.setName(updatedRecruiter.getName());
        recruiter.setEmail(updatedRecruiter.getEmail());
        recruiter.setPhone(updatedRecruiter.getPhone());
        recruiter.setDesignation(updatedRecruiter.getDesignation());
        recruiter.setDepartment(updatedRecruiter.getDepartment());

        if (updatedRecruiter.getCompany() != null) {

            Long companyId = updatedRecruiter.getCompany().getId();

            Company company = companyRepository.findById(companyId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Company not found with ID: " + companyId));

            recruiter.setCompany(company);
        }

        return recruiterRepository.save(recruiter);
    }

    // Delete Recruiter
    public void deleteRecruiter(Long id) {

        Recruiter recruiter = getRecruiterById(id);
        recruiterRepository.delete(recruiter);
    }
}
