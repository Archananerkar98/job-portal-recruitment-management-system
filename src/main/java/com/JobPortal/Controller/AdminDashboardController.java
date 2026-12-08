
package com.JobPortal.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.JobPortal.DTO.AdminDashboardDTO;
import com.JobPortal.Service.AdminDashboardService;

@RestController
@RequestMapping("/admin")
public class AdminDashboardController {

    @Autowired
    private AdminDashboardService adminDashboardService;

    // Get Admin Dashboard Statistics
    @GetMapping("/dashboard")
    public AdminDashboardDTO getDashboardData() {

        return adminDashboardService.getDashboardData();
    }
}
