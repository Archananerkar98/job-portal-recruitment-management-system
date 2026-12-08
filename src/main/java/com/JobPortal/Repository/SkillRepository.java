
package com.JobPortal.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.JobPortal.Entity.Skill;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    boolean existsBySkillNameIgnoreCase(String skillName);

    List<Skill> findByUserId(Long userId);
}
