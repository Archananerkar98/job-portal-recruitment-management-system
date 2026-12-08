
package com.JobPortal.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.JobPortal.Entity.Interview;
import com.JobPortal.Service.InterviewService;

@RestController
@RequestMapping("/interviews")
public class InterviewController {

    @Autowired
    private InterviewService interviewService;

    // Schedule Interview
    @PostMapping
    public Interview scheduleInterview(@RequestBody Interview interview) {
        return interviewService.scheduleInterview(interview);
    }

    // Get All Interviews
    @GetMapping
    public List<Interview> getAllInterviews() {
        return interviewService.getAllInterviews();
    }

    // Get Interview By ID
    @GetMapping("/{id}")
    public Interview getInterviewById(@PathVariable Long id) {
        return interviewService.getInterviewById(id);
    }

    // Get Interviews By Application ID
    @GetMapping("/application/{applicationId}")
    public List<Interview> getInterviewsByApplicationId(
            @PathVariable Long applicationId) {

        return interviewService.getInterviewsByApplicationId(applicationId);
    }

    // Update Interview
    @PutMapping("/{id}")
    public Interview updateInterview(
            @PathVariable Long id,
            @RequestBody Interview interview) {

        return interviewService.updateInterview(id, interview);
    }

    // Cancel Interview
    @PutMapping("/{id}/cancel")
    public Interview cancelInterview(@PathVariable Long id) {
        return interviewService.cancelInterview(id);
    }

    // Update Interview Status
    @PutMapping("/{id}/status")
    public Interview updateInterviewStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        return interviewService.updateInterviewStatus(id, status);
    }
}
