
package com.JobPortal.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.JobPortal.Entity.Education;

@Repository
public interface EducationRepository extends JpaRepository<Education, Long> {

    List<Education> findByUser_Id(Long userId);

    boolean existsByUser_Id(Long userId);
}
