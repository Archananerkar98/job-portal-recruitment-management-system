
package com.JobPortal.Service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.JobPortal.Entity.JobApplication;
import com.JobPortal.Entity.JobSeekerProfile;
import com.JobPortal.Entity.User;

import com.JobPortal.Exception.ResourceNotFoundException;

import com.JobPortal.Repository.JobSeekerProfileRepository;
import com.JobPortal.Repository.UserRepository;

@Service
public class JobSeekerProfileService {

    private final JobSeekerProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final JobApplicationService applicationService;

    public JobSeekerProfileService(
            JobSeekerProfileRepository profileRepository,
            UserRepository userRepository,
            JobApplicationService applicationService) {

        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
        this.applicationService = applicationService;
    }

    // Get logged-in user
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

        return user;
    }

    // Create Profile
    public JobSeekerProfile createProfile(JobSeekerProfile profile) {

        User user = getLoggedInUser();

        if (!"JOB_SEEKER".equals(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Job Seekers can create profiles");
        }

        if (profileRepository.existsByUserId(user.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Profile already exists for this user");
        }

        if (profileRepository.existsByEmail(profile.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Profile already exists with this email");
        }

        profile.setUser(user);

        return profileRepository.save(profile);
    }

    // Get All Profiles
    public List<JobSeekerProfile> getAllProfiles() {
        return profileRepository.findAll();
    }

    // Get Profile By ID
    public JobSeekerProfile getProfileById(Long id) {

        return profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Profile not found with ID: " + id));
    }

    // Get Profile By Email
    public JobSeekerProfile getProfileByEmail(String email) {

        JobSeekerProfile profile =
                profileRepository.findByEmail(email);

        if (profile == null) {
            throw new ResourceNotFoundException(
                    "Profile not found with email: " + email);
        }

        return profile;
    }

    // Update Profile
    public JobSeekerProfile updateProfile(
            Long id, JobSeekerProfile updatedProfile) {

        User user = getLoggedInUser();

        if (!"JOB_SEEKER".equals(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Job Seekers can update profiles");
        }

        JobSeekerProfile existingProfile = getProfileById(id);

        if (existingProfile.getUser() == null ||
                !existingProfile.getUser().getId().equals(user.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only update your own profile");
        }

        existingProfile.setFullName(updatedProfile.getFullName());
        existingProfile.setPhoneNumber(updatedProfile.getPhoneNumber());
        existingProfile.setGender(updatedProfile.getGender());
        existingProfile.setDateOfBirth(updatedProfile.getDateOfBirth());
        existingProfile.setAddress(updatedProfile.getAddress());
        existingProfile.setCity(updatedProfile.getCity());
        existingProfile.setState(updatedProfile.getState());
        existingProfile.setCountry(updatedProfile.getCountry());
        existingProfile.setHighestQualification(
                updatedProfile.getHighestQualification());
        existingProfile.setUniversity(updatedProfile.getUniversity());
        existingProfile.setPassingYear(updatedProfile.getPassingYear());
        existingProfile.setTechnicalSkills(
                updatedProfile.getTechnicalSkills());
        existingProfile.setProfessionalSkills(
                updatedProfile.getProfessionalSkills());
        existingProfile.setExperience(updatedProfile.getExperience());
        existingProfile.setCurrentCompany(updatedProfile.getCurrentCompany());
        existingProfile.setCurrentDesignation(
                updatedProfile.getCurrentDesignation());

        return profileRepository.save(existingProfile);
    }

    // Get Logged-in Job Seeker Profile
    public JobSeekerProfile getMyProfile() {

        User user = getLoggedInUser();

        if (!"JOB_SEEKER".equals(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Job Seekers can access their profile");
        }

        JobSeekerProfile profile =
                profileRepository.findByUserId(user.getId());

        if (profile == null) {
            throw new ResourceNotFoundException(
                    "Profile not found for logged-in user");
        }

        return profile;
    }

    // Verify ownership before uploading a resume
    public JobSeekerProfile getProfileForResumeUpload(Long profileId) {

        User user = getLoggedInUser();

        if (!"JOB_SEEKER".equals(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Job Seekers can upload resumes");
        }

        JobSeekerProfile profile = getProfileById(profileId);

        if (profile.getUser() == null ||
                !profile.getUser().getId().equals(user.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only upload resume to your own profile");
        }

        return profile;
    }

    // Update Resume File Name
    public JobSeekerProfile updateResumeFileName(
            Long profileId, String fileName) {

        JobSeekerProfile profile =
                getProfileForResumeUpload(profileId);

        profile.setResumeFileName(fileName);

        return profileRepository.save(profile);
    }

    // Verify permission before downloading own resume
    public JobSeekerProfile getProfileForResumeDownload(String fileName) {

        User user = getLoggedInUser();

        JobSeekerProfile profile =
                profileRepository.findByResumeFileName(fileName);

        if (profile == null) {
            throw new ResourceNotFoundException("Resume not found");
        }

        if ("ADMIN".equals(user.getRole())) {
            return profile;
        }

        if (!"JOB_SEEKER".equals(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to download resumes");
        }

        if (profile.getUser() == null ||
                !profile.getUser().getId().equals(user.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only download your own resume");
        }

        return profile;
    }

    // Verify permission before recruiter downloads an applicant's resume
    public JobSeekerProfile getProfileForApplicationResumeDownload(
            Long applicationId) {

        // This also verifies recruiter company ownership or Admin permission
        JobApplication application =
                applicationService.getApplicationForResumeDownload(
                        applicationId);

        // Find candidate profile using application user ID
        JobSeekerProfile profile =
                profileRepository.findByUserId(application.getUserId());

        if (profile == null) {
            throw new ResourceNotFoundException(
                    "Candidate profile not found");
        }

        // Verify that application and profile have the same resume filename
        if (application.getResumeFileName() == null ||
                profile.getResumeFileName() == null ||
                !application.getResumeFileName()
                        .equals(profile.getResumeFileName())) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Candidate resume not found or no longer available");
        }

        return profile;
    }

    // Delete Profile
    public void deleteProfile(Long id) {

        User user = getLoggedInUser();

        if (!"JOB_SEEKER".equals(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only Job Seekers can delete profiles");
        }

        JobSeekerProfile profile = getProfileById(id);

        if (profile.getUser() == null ||
                !profile.getUser().getId().equals(user.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only delete your own profile");
        }

        profileRepository.delete(profile);
    }
}
