
package com.JobPortal.Service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.JobPortal.Entity.PasswordResetToken;
import com.JobPortal.Entity.User;
import com.JobPortal.Repository.PasswordResetTokenRepository;
import com.JobPortal.Repository.UserRepository;

@Service
public class PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordResetService(
            UserRepository userRepository,
            PasswordResetTokenRepository tokenRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // FORGOT PASSWORD
    public void forgotPassword(String email) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        // Delete previous token
        tokenRepository.findByUserId(user.getId())
                .ifPresent(tokenRepository::delete);

        // Generate new token
        PasswordResetToken resetToken = new PasswordResetToken();

        resetToken.setToken(UUID.randomUUID().toString());
        resetToken.setUserId(user.getId());
        resetToken.setExpiryDate(
                LocalDateTime.now().plusMinutes(15));
        resetToken.setUsed(false);

        tokenRepository.save(resetToken);

        // Temporary local testing only
        System.out.println(
                "TEST RESET TOKEN: " + resetToken.getToken());
    }

    // RESET PASSWORD
    @Transactional
    public void resetPassword(String token, String newPassword) {

        if (token == null || token.trim().isEmpty()) {
            throw new RuntimeException("Token is required");
        }

        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new RuntimeException("New password is required");
        }

        String cleanToken = token.trim();

        PasswordResetToken resetToken = tokenRepository
                .findByToken(cleanToken)
                .orElseThrow(() ->
                        new RuntimeException("Invalid token"));

        if (resetToken.isUsed()
                || resetToken.getExpiryDate()
                        .isBefore(LocalDateTime.now())) {

            throw new RuntimeException(
                    "Token expired or already used");
        }

        User user = userRepository.findById(
                resetToken.getUserId())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        user.setPassword(
                passwordEncoder.encode(newPassword));

        userRepository.save(user);

        resetToken.setUsed(true);
        tokenRepository.save(resetToken);
    }
}
