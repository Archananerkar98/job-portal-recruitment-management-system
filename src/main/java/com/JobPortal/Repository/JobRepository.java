
package com.JobPortal.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.JobPortal.Entity.Job;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByTitleContainingIgnoreCase(String title);

    List<Job> findByLocationIgnoreCase(String location);

    List<Job> findByStatusIgnoreCase(String status);

    List<Job> findByTitleContainingIgnoreCaseAndStatusIgnoreCase(
            String title, String status);

    List<Job> findByLocationIgnoreCaseAndStatusIgnoreCase(
            String location, String status);

    long countByCompany_Id(Long companyId);

    long countByCompany_IdAndStatusIgnoreCase(
            Long companyId, String status);

    @Query(value = """
            SELECT * FROM jobs j
            WHERE LOWER(j.status) = 'active'
            AND
            (CAST(:title AS TEXT) IS NULL
                OR LOWER(j.title) LIKE LOWER(CONCAT('%', CAST(:title AS TEXT), '%')))
            AND
            (CAST(:location AS TEXT) IS NULL
                OR LOWER(j.location) LIKE LOWER(CONCAT('%', CAST(:location AS TEXT), '%')))
            AND
            (CAST(:employmentType AS TEXT) IS NULL
                OR LOWER(j.employment_type) = LOWER(CAST(:employmentType AS TEXT)))
            AND
            (CAST(:minSalary AS DOUBLE PRECISION) IS NULL
                OR j.salary >= CAST(:minSalary AS DOUBLE PRECISION))
            AND
            (CAST(:maxSalary AS DOUBLE PRECISION) IS NULL
                OR j.salary <= CAST(:maxSalary AS DOUBLE PRECISION))
            """, nativeQuery = true)
    List<Job> searchJobs(
            @Param("title") String title,
            @Param("location") String location,
            @Param("employmentType") String employmentType,
            @Param("minSalary") Double minSalary,
            @Param("maxSalary") Double maxSalary
    );
}
