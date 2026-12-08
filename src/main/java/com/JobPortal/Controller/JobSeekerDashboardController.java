
package com.JobPortal.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.JobPortal.DTO.JobSeekerDashboardDTO;
import com.JobPortal.Service.JobSeekerDashboardService;

@RestController
@RequestMapping("/jobseeker/dashboard")
public class JobSeekerDashboardController {

    private final JobSeekerDashboardService dashboardService;

    public JobSeekerDashboardController(
            JobSeekerDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public JobSeekerDashboardDTO getDashboard() {
        return dashboardService.getDashboard();
    }
}
