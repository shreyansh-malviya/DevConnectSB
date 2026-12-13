package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;

import java.time.LocalDateTime;

/**
 * Bounded view of a single ProjectMember row, embedded inside
 * ProjectResponseDTO. Uses DeveloperSummaryDTO (not the full Developer
 * response/entity) to avoid a recursive/unbounded JSON graph
 * (Project -> member -> developer -> enrolledProjects -> ...).
 */
public class ProjectMemberSummaryDTO {

    private DeveloperSummaryDTO developer;
    private String role;
    private LocalDateTime joinedAt;

    public ProjectMemberSummaryDTO() {}

    public ProjectMemberSummaryDTO(DeveloperSummaryDTO developer, String role, LocalDateTime joinedAt) {
        this.developer = developer;
        this.role = role;
        this.joinedAt = joinedAt;
    }

    public DeveloperSummaryDTO getDeveloper() {
        return developer;
    }

    public void setDeveloper(DeveloperSummaryDTO developer) {
        this.developer = developer;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}
