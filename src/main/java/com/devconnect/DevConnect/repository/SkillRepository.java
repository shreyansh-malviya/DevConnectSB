package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * SkillRepository backs the find-or-create lookup used when a Developer
 * payload supplies skills as plain name strings (CreateDeveloperRequestDTO /
 * UpdateDeveloperRequestDTO / PatchDeveloperRequestDTO all use List<String>,
 * not Skill entities) — the service layer resolves each name to an existing
 * Skill row, or creates one, before assigning the relationship.
 */
@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    Optional<Skill> findByNameIgnoreCase(String name);
}
