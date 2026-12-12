package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Database access for Developer entities.
 *
 * Spring Data JPA generates the implementation of these methods at startup.
 * Method names such as "existsByEmailIgnoreCase" are parsed into SQL
 * automatically (derived queries).
 */
@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    List<Developer> findAllByOrderByDeveloperIdAsc();

    Optional<Developer> findByEmail(String email);

    Optional<Developer> findByPhoneNumber(String phoneNumber);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByGithubUrlIgnoreCase(String githubUrl);

    boolean existsByLinkedInUrlIgnoreCase(String linkedInUrl);

    /*
     * The ...AndDeveloperIdNot variants are used when updating a developer:
     * the developer's own row must not count as a duplicate.
     */
    boolean existsByEmailIgnoreCaseAndDeveloperIdNot(String email, Long developerId);

    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);

    boolean existsByGithubUrlIgnoreCaseAndDeveloperIdNot(String githubUrl, Long developerId);

    boolean existsByLinkedInUrlIgnoreCaseAndDeveloperIdNot(String linkedInUrl, Long developerId);

    /**
     * Custom JPQL query for skill search.
     *
     * JPQL uses entity and field names, not table and column names.
     * LOWER(...) makes the search case-insensitive; DISTINCT prevents the same
     * developer appearing twice when several rows match.
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s " +
            "WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Developer> findDevelopersBySkill(@Param("skillName") String skillName);
}
