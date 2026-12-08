package com.JobPortal.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.JobPortal.Entity.Company;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    boolean existsByCompanyName(String companyName);

}