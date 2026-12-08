
package com.JobPortal.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.JobPortal.Entity.JobCategory;

public interface JobCategoryRepository extends JpaRepository<JobCategory, Long> {

    boolean existsByCategoryNameIgnoreCase(String categoryName);

}
