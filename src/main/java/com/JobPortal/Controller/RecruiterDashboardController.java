
package com.JobPortal.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.JobPortal.DTO.RecruiterDashboardDTO;
import com.JobPortal.Service.RecruiterDashboardService;

@RestController
@RequestMapping("/recruiter/dashboard")
public class RecruiterDashboardController {

    private final RecruiterDashboardService dashboardService;

    public RecruiterDashboardController(
            RecruiterDashboardService dashboardService) {

        this.dashboardService = dashboardService;
    }

    @GetMapping
    public RecruiterDashboardDTO getDashboard() {

        return dashboardService.getDashboard();
    }
}
