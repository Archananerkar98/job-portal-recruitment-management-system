package com.JobPortal.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.JobPortal.Entity.Recruiter;

public interface RecruiterRepository extends JpaRepository<Recruiter, Long> {

    boolean existsByEmail(String email);

    Recruiter findByEmail(String email);
}