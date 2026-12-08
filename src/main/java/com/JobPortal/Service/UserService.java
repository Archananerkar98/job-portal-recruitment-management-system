
package com.JobPortal.Service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.JobPortal.Exception.EmailAlreadyExistsException;
import com.JobPortal.Entity.User;
import com.JobPortal.Repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
   
    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User registerUser(User user) {

        // Check duplicate email
    	if (userRepository.existsByEmail(user.getEmail())) {
    	    throw new EmailAlreadyExistsException("Email already registered");
    	}

        // Encrypt password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Set default role for public registration
        user.setRole("JOB_SEEKER");

        // Save user in database
        return userRepository.save(user);
    }
    
    public void resetPassword(String email, String newPassword) {

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        user.setPassword(passwordEncoder.encode(newPassword));

        userRepository.save(user);
    }
}
