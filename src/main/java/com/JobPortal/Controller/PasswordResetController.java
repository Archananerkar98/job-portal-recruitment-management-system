
package com.JobPortal.Controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.JobPortal.Service.PasswordResetService;

@RestController
@RequestMapping("/auth")
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public PasswordResetController(
            PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(
            @RequestBody Map<String, String> request) {

        passwordResetService.forgotPassword(request.get("email"));

        return ResponseEntity.ok(
                Map.of("message", "Password reset token generated successfully"));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(
            @RequestBody Map<String, String> request) {

        passwordResetService.resetPassword(
                request.get("token"),
                request.get("newPassword"));

        return ResponseEntity.ok(
                Map.of("message", "Password reset successfully"));
    }
}
