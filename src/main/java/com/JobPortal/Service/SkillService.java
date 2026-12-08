
package com.JobPortal.Service;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.JobPortal.Entity.Skill;
import com.JobPortal.Entity.User;
import com.JobPortal.Repository.SkillRepository;
import com.JobPortal.Repository.UserRepository;

@Service
public class SkillService {

    private final SkillRepository skillRepository;
    private final UserRepository userRepository;

    public SkillService(
            SkillRepository skillRepository,
            UserRepository userRepository) {
        this.skillRepository = skillRepository;
        this.userRepository = userRepository;
    }

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {
            throw new RuntimeException("User is not authenticated");
        }

        String email = authentication.getName();

        User user = userRepository.findByEmail(email);

        if (user == null) {
            throw new RuntimeException("Logged-in user not found");
        }

        return user;
    }

    private Skill getSkillOwnedByUser(Long id, User user) {

        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Skill not found"));

        if (skill.getUser() == null ||
                !skill.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You are not allowed to access this skill");
        }

        return skill;
    }

    public Skill addSkill(Skill skill) {

        if (skill.getSkillName() == null ||
                skill.getSkillName().trim().isEmpty()) {
            throw new RuntimeException("Skill name is required");
        }

        String skillName = skill.getSkillName().trim();

        if (skillRepository.existsBySkillNameIgnoreCase(skillName)) {
            throw new RuntimeException("Skill already exists");
        }

        skill.setId(null);
        skill.setSkillName(skillName);
        skill.setUser(getLoggedInUser());

        return skillRepository.save(skill);
    }

    public List<Skill> getAllSkills() {

        User user = getLoggedInUser();

        return skillRepository.findByUserId(user.getId());
    }

    public Skill getSkillById(Long id) {

        User user = getLoggedInUser();

        return getSkillOwnedByUser(id, user);
    }

    public Skill updateSkill(Long id, Skill updatedSkill) {

        User user = getLoggedInUser();

        Skill existingSkill = getSkillOwnedByUser(id, user);

        if (updatedSkill.getSkillName() == null ||
                updatedSkill.getSkillName().trim().isEmpty()) {
            throw new RuntimeException("Skill name is required");
        }

        String newName = updatedSkill.getSkillName().trim();

        if (!existingSkill.getSkillName().equalsIgnoreCase(newName)
                && skillRepository.existsBySkillNameIgnoreCase(newName)) {
            throw new RuntimeException("Skill already exists");
        }

        existingSkill.setSkillName(newName);
        existingSkill.setProficiencyLevel(
                updatedSkill.getProficiencyLevel());
        existingSkill.setSkillType(updatedSkill.getSkillType());

        return skillRepository.save(existingSkill);
    }

    public void deleteSkill(Long id) {

        User user = getLoggedInUser();

        Skill skill = getSkillOwnedByUser(id, user);

        skillRepository.delete(skill);
    }
}
