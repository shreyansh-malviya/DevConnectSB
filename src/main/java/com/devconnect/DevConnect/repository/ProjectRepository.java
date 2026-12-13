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
     * Derived query: all projects owned by a given developer
     * (SELECT * FROM projects WHERE owner_id = ?). Backs
     * GET /api/v1/developers/{id}/projects.
     */
    List<Project> findByOwner_DeveloperId(Long developerId);

    /**
     * Skill-based search for Project. Project has no direct relationship to
     * Skill in the entity model, so per the assignment's instruction to
     * retain the existing entity model rather than add new fields, this
     * reuses the existing relationships: Project -> owner -> skills and
     * Project -> members -> developer -> skills. A project matches if
     * EITHER its owner OR any of its members has the given skill — the
     * owner is a developer working on the project just as much as a member
     * is, so excluding them would under-match.
     */
    @Query("SELECT DISTINCT p FROM Project p " +
            "LEFT JOIN p.owner o LEFT JOIN o.skills os " +
            "LEFT JOIN p.members m LEFT JOIN m.developer d LEFT JOIN d.skills ds " +
            "WHERE LOWER(os.name) = LOWER(:skillName) OR LOWER(ds.name) = LOWER(:skillName)")
    List<Project> findProjectsBySkill(@Param("skillName") String skill);
}
