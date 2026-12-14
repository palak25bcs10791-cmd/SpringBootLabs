package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Duplicate rule: one developer cannot own two projects with the same title.
    // "ProjectOwner_Id" = go into the projectOwner field, then its "id" field.
    boolean existsByProjectTitleIgnoreCaseAndProjectOwner_Id(String projectTitle, Long ownerId);

    // Same rule, but ignoring the project we are currently updating.
    boolean existsByProjectTitleIgnoreCaseAndProjectOwner_IdAndProjectIdNot(
            String projectTitle, Long ownerId, Long projectId);

    // Skill search: matches the plain-text "skills" list OR the "techStack" Skill entities.
    // LEFT JOIN + DISTINCT so a project is returned once even if several skills match.
    @Query("SELECT DISTINCT p FROM Project p " +
           "LEFT JOIN p.skills s " +
           "LEFT JOIN p.techStack t " +
           "WHERE LOWER(s) = LOWER(:skill) OR LOWER(t.name) = LOWER(:skill)")
    List<Project> searchBySkill(@Param("skill") String skill);

    // Projects of a developer = projects they OWN + projects they are a MEMBER of.
    @Query("SELECT DISTINCT p FROM Project p " +
           "LEFT JOIN p.members m " +
           "WHERE p.projectOwner.id = :developerId OR m.developer.id = :developerId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);
}
