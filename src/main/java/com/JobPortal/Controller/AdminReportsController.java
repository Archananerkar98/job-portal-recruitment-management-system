
package com.JobPortal.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.JobPortal.DTO.AdminReportsDTO;
import com.JobPortal.Service.AdminReportsService;

@RestController
@RequestMapping("/admin/reports")
public class AdminReportsController {

    private final AdminReportsService reportsService;

    public AdminReportsController(AdminReportsService reportsService) {
        this.reportsService = reportsService;
    }

    @GetMapping("/applications")
    public ResponseEntity<AdminReportsDTO> getApplicationReport() {
        return ResponseEntity.ok(
                reportsService.getApplicationReport()
        );
    }
}
