
package com.JobPortal.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.JobPortal.Entity.JobSeekerProfile;

public interface JobSeekerProfileRepository
        extends JpaRepository<JobSeekerProfile, Long> {

    boolean existsByEmail(String email);

    boolean existsByUserId(Long userId);

    JobSeekerProfile findByEmail(String email);

    JobSeekerProfile findByUserId(Long userId);

    JobSeekerProfile findByResumeFileName(String resumeFileName);
}
