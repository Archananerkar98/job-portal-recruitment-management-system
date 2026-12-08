
package com.JobPortal.Service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.JobPortal.Entity.Experience;
import com.JobPortal.Entity.User;
import com.JobPortal.Repository.ExperienceRepository;
import com.JobPortal.Repository.UserRepository;

@Service
public class ExperienceService {

    private final ExperienceRepository experienceRepository;
    private final UserRepository userRepository;

    public ExperienceService(
            ExperienceRepository experienceRepository,
            UserRepository userRepository) {
        this.experienceRepository = experienceRepository;
        this.userRepository = userRepository;
    }

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Please login");
        }

        User user = userRepository.findByEmail(authentication.getName());

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "User not found");
        }

        if (!"JOB_SEEKER".equals(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Job Seekers can manage experience");
        }

        return user;
    }

    // Add Experience
    public Experience addExperience(Experience experience) {

        User user = getLoggedInUser();

        experience.setId(null);
        experience.setUser(user);

        return experienceRepository.save(experience);
    }

    // Get My Experiences
    public List<Experience> getMyExperiences() {

        User user = getLoggedInUser();

        return experienceRepository.findByUser_Id(user.getId());
    }

    // Update Experience
    public Experience updateExperience(
            Long id, Experience updatedExperience) {

        User user = getLoggedInUser();

        Experience existingExperience =
                experienceRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Experience not found"));

        if (existingExperience.getUser() == null ||
                !existingExperience.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only update your own experience");
        }

        existingExperience.setCompanyName(
                updatedExperience.getCompanyName());
        existingExperience.setJobTitle(
                updatedExperience.getJobTitle());
        existingExperience.setEmploymentType(
                updatedExperience.getEmploymentType());
        existingExperience.setStartDate(
                updatedExperience.getStartDate());
        existingExperience.setEndDate(
                updatedExperience.getEndDate());
        existingExperience.setResponsibilities(
                updatedExperience.getResponsibilities());
        existingExperience.setCurrentJob(
                updatedExperience.isCurrentJob());

        return experienceRepository.save(existingExperience);
    }

    // Delete Experience
    public void deleteExperience(Long id) {

        User user = getLoggedInUser();

        Experience experience =
                experienceRepository.findById(id)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Experience not found"));

        if (experience.getUser() == null ||
                !experience.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only delete your own experience");
        }

        experienceRepository.delete(experience);
    }
}
