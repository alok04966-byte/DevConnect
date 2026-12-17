package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    /**
     * Checks if an owner already has a project with the same title (case-insensitive).
     */
    boolean existsByProjectTitleIgnoreCaseAndOwnerDeveloperId(String projectTitle, Long ownerId);

    /**
     * Checks if an owner has another project (excluding projectId) with the same title.
     */
    boolean existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
            String projectTitle,
            Long ownerId,
            Long projectId
    );

    /**
     * Searches projects whose tech stack contains a skill matching skillName (case-insensitive).
     * Uses DISTINCT to prevent duplicate projects when joining collections.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findByTechStackSkillNameIgnoreCase(@Param("skillName") String skillName);

    /**
     * Retrieves all projects owned by or involving the given developer via ProjectMember.
     * Uses DISTINCT so a developer who is both owner and a recorded member appears once per project.
     */
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId")
    List<Project> findByDeveloperId(@Param("developerId") Long developerId);
}
