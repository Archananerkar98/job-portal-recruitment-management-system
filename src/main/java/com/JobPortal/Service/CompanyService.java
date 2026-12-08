
package com.JobPortal.Service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.JobPortal.Entity.Company;
import com.JobPortal.Exception.ResourceNotFoundException;
import com.JobPortal.Repository.CompanyRepository;
import com.JobPortal.Repository.JobRepository;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;

    public CompanyService(
            CompanyRepository companyRepository,
            JobRepository jobRepository) {

        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
    }

    // Create company
    public Company createCompany(Company company) {

        if (companyRepository.existsByCompanyName(
                company.getCompanyName())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Company already exists"
            );
        }

        return companyRepository.save(company);
    }

    // Get all companies
    public List<Company> getAllCompanies() {

        return companyRepository.findAll();
    }

    // Get company by ID
    public Company getCompanyById(Long id) {

        return companyRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Company not found with ID: " + id
                        ));
    }

    // Update company
    public Company updateCompany(
            Long id,
            Company updatedCompany) {

        Company existingCompany = companyRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Company not found with ID: " + id
                        ));

        existingCompany.setCompanyName(
                updatedCompany.getCompanyName());

        existingCompany.setDescription(
                updatedCompany.getDescription());

        existingCompany.setWebsite(
                updatedCompany.getWebsite());

        existingCompany.setIndustry(
                updatedCompany.getIndustry());

        existingCompany.setLocation(
                updatedCompany.getLocation());

        existingCompany.setContactEmail(
                updatedCompany.getContactEmail());

        existingCompany.setContactPhone(
                updatedCompany.getContactPhone());

        return companyRepository.save(existingCompany);
    }

    // Delete company safely
    @Transactional
    public void deleteCompany(Long id) {

        Company company = companyRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Company not found with ID: " + id
                        ));

        // Check assigned recruiters
        if (company.getRecruiters() != null
                && !company.getRecruiters().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete company because recruiters are assigned to it"
            );
        }

        // Check assigned jobs
        long jobCount = jobRepository.countByCompany_Id(id);

        if (jobCount > 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete company because jobs are associated with it"
            );
        }

        companyRepository.delete(company);
    }
}
