package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Projects owned by one developer (Project.owner is the ManyToOne relationship).
    List<Project> findByOwnerDeveloperId(Long developerId);

    // Duplicate rule: one owner cannot have two projects with the same title (case-insensitive).
    Project findFirstByOwnerDeveloperIdAndTitleIgnoreCase(Long developerId, String title);

    // Skill search: projects whose owner has the skill.
    // DISTINCT avoids duplicate projects when the owner matches through more than one row.
    @Query("SELECT DISTINCT p FROM Project p JOIN p.owner o JOIN o.skills s " +
            "WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findProjectsByOwnerSkill(@Param("skillName") String skillName);
}
