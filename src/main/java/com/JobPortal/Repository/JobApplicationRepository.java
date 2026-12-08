
package com.JobPortal.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.JobPortal.Entity.JobApplication;
import java.util.List;

public interface JobApplicationRepository
        extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findByUserId(Long userId);

    List<JobApplication> findByJobId(Long jobId);

    boolean existsByJobIdAndUserId(Long jobId, Long userId);

    boolean existsByJobIdAndUserIdAndStatusNotIgnoreCase(
            Long jobId, Long userId, String status);

    boolean existsByJobId(Long jobId);

    @Query("SELECT COUNT(a) FROM JobApplication a, Job j " +
           "WHERE j.id = a.jobId AND j.company.id = :companyId")
    long countApplicationsByCompany(
            @Param("companyId") Long companyId);

    @Query("SELECT COUNT(a) FROM JobApplication a, Job j " +
           "WHERE j.id = a.jobId AND j.company.id = :companyId " +
           "AND UPPER(a.status) IN ('APPLIED', 'UNDER_REVIEW')")
    long countPendingApplicationsByCompany(
            @Param("companyId") Long companyId);

    @Query("SELECT COUNT(a) FROM JobApplication a, Job j " +
           "WHERE j.id = a.jobId AND j.company.id = :companyId " +
           "AND UPPER(a.status) = 'SHORTLISTED'")
    long countShortlistedByCompany(
            @Param("companyId") Long companyId);

    long countByUserId(Long userId);

    long countByUserIdAndStatusIgnoreCase(
            Long userId, String status);

    // Admin Reports - application status counts
    long countByStatusIgnoreCase(String status);
}
