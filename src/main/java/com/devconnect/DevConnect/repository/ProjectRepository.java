package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Database access for Project entities.
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findAllByOrderByProjectIdAsc();

    /**
     * Search projects by one of their required skills (case-insensitive).
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.skills s " +
            "WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findProjectsBySkill(@Param("skillName") String skillName);

    /**
     * All projects where the developer is either the owner OR an enrolled
     * member. This uses the existing Project.owner and Project.members
     * relationships from the starter.
     */
    @Query("SELECT DISTINCT p FROM Project p " +
            "LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId " +
            "   OR m.developer.developerId = :developerId " +
            "ORDER BY p.projectId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);
}
