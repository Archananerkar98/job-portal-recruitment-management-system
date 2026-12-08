
package com.JobPortal.Service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.JobPortal.Entity.JobCategory;
import com.JobPortal.Repository.JobCategoryRepository;

@Service
public class JobCategoryService {

    private final JobCategoryRepository jobCategoryRepository;

    public JobCategoryService(JobCategoryRepository jobCategoryRepository) {
        this.jobCategoryRepository = jobCategoryRepository;
    }

    // Add Category
    public JobCategory addCategory(JobCategory category) {

        if (category.getCategoryName() == null ||
            category.getCategoryName().trim().isEmpty()) {
            throw new RuntimeException("Category name is required");
        }

        String categoryName = category.getCategoryName().trim();

        if (jobCategoryRepository.existsByCategoryNameIgnoreCase(categoryName)) {
            throw new RuntimeException("Category already exists");
        }

        category.setCategoryName(categoryName);

        return jobCategoryRepository.save(category);
    }

    // Get All Categories
    public List<JobCategory> getAllCategories() {
        return jobCategoryRepository.findAll();
    }

    // Get Category By ID
    public JobCategory getCategoryById(Long id) {
        return jobCategoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
    }

    // Update Category
    public JobCategory updateCategory(Long id, JobCategory updatedCategory) {

        JobCategory category = getCategoryById(id);

        if (updatedCategory.getCategoryName() == null ||
            updatedCategory.getCategoryName().trim().isEmpty()) {
            throw new RuntimeException("Category name is required");
        }

        String categoryName = updatedCategory.getCategoryName().trim();

        if (!category.getCategoryName().equalsIgnoreCase(categoryName) &&
            jobCategoryRepository.existsByCategoryNameIgnoreCase(categoryName)) {
            throw new RuntimeException("Category already exists");
        }

        category.setCategoryName(categoryName);
        category.setDescription(updatedCategory.getDescription());

        return jobCategoryRepository.save(category);
    }

    // Delete Category
    public void deleteCategory(Long id) {

        JobCategory category = getCategoryById(id);

        jobCategoryRepository.delete(category);
    }
}
