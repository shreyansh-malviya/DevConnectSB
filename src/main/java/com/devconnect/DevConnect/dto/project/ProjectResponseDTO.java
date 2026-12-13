package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response shape for a single Project or an entry in a Project list. The
 * owner is embedded as a bounded DeveloperSummaryDTO (id/name/email only),
 * never the full Developer entity or even the full DeveloperResponseDTO, to
 * keep this response flat and avoid leaking persistence entities.
 */
public class ProjectResponseDTO {

    private Long projectId;
    private String title;
    private String description;
    private String status;
    private DeveloperSummaryDTO owner;
    private List<ProjectMemberSummaryDTO> members;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ProjectResponseDTO() {}

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public DeveloperSummaryDTO getOwner() {
        return owner;
    }

    public void setOwner(DeveloperSummaryDTO owner) {
        this.owner = owner;
    }

    public List<ProjectMemberSummaryDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberSummaryDTO> members) {
        this.members = members;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
