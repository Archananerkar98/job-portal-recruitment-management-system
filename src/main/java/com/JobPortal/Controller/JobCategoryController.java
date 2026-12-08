
package com.JobPortal.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.JobPortal.Entity.JobCategory;
import com.JobPortal.Service.JobCategoryService;

@RestController
@RequestMapping("/job-categories")
public class JobCategoryController {

    private final JobCategoryService jobCategoryService;

    public JobCategoryController(JobCategoryService jobCategoryService) {
        this.jobCategoryService = jobCategoryService;
    }

    // Add Category
    @PostMapping
    public ResponseEntity<JobCategory> addCategory(
            @RequestBody JobCategory category) {

        return new ResponseEntity<>(
                jobCategoryService.addCategory(category),
                HttpStatus.CREATED);
    }

    // Get All Categories
    @GetMapping
    public ResponseEntity<List<JobCategory>> getAllCategories() {

        return ResponseEntity.ok(
                jobCategoryService.getAllCategories());
    }

    // Get Category By ID
    @GetMapping("/{id}")
    public ResponseEntity<JobCategory> getCategoryById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                jobCategoryService.getCategoryById(id));
    }

    // Update Category
    @PutMapping("/{id}")
    public ResponseEntity<JobCategory> updateCategory(
            @PathVariable Long id,
            @RequestBody JobCategory category) {

        return ResponseEntity.ok(
                jobCategoryService.updateCategory(id, category));
    }

    // Delete Category
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable Long id) {

        jobCategoryService.deleteCategory(id);

        return ResponseEntity.noContent().build();
    }
}
