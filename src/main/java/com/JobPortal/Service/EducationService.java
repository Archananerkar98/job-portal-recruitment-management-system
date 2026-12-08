
package com.JobPortal.Service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.JobPortal.Entity.Education;
import com.JobPortal.Entity.User;
import com.JobPortal.Repository.EducationRepository;
import com.JobPortal.Repository.UserRepository;

@Service
public class EducationService {

    private final EducationRepository educationRepository;
    private final UserRepository userRepository;

    public EducationService(
            EducationRepository educationRepository,
            UserRepository userRepository) {
        this.educationRepository = educationRepository;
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
                    "Only Job Seekers can manage education");
        }

        return user;
    }

    // Add Education
    public Education addEducation(Education education) {

        User user = getLoggedInUser();

        education.setId(null);
        education.setUser(user);

        return educationRepository.save(education);
    }

    // Get My Education
    public List<Education> getMyEducation() {

        User user = getLoggedInUser();

        return educationRepository.findByUser_Id(user.getId());
    }

    // Update My Education
    public Education updateEducation(Long id, Education updatedEducation) {

        User user = getLoggedInUser();

        Education existingEducation = educationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Education not found"));

        if (existingEducation.getUser() == null ||
                !existingEducation.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only update your own education");
        }

        existingEducation.setDegree(updatedEducation.getDegree());
        existingEducation.setInstitution(updatedEducation.getInstitution());
        existingEducation.setFieldOfStudy(updatedEducation.getFieldOfStudy());
        existingEducation.setStartYear(updatedEducation.getStartYear());
        existingEducation.setEndYear(updatedEducation.getEndYear());
        existingEducation.setGrade(updatedEducation.getGrade());

        return educationRepository.save(existingEducation);
    }

    // Delete My Education
    public void deleteEducation(Long id) {

        User user = getLoggedInUser();

        Education education = educationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Education not found"));

        if (education.getUser() == null ||
                !education.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only delete your own education");
        }

        educationRepository.delete(education);
    }
}
