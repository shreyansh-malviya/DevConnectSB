package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Full-update (PUT) contract for Project. Every field is required — a PUT
 * replaces the whole resource, mirroring UpdateDeveloperRequestDTO's pattern.
 */
public class UpdateProjectRequestDTO {

    @NotBlank(message = "Title is required and must not be blank")
    private String title;

    @NotBlank(message = "Description is required and must not be blank")
    private String description;

    @NotBlank(message = "Status is required")
    private String status;

    @NotNull(message = "ownerId is required — a project must have an owning developer")
    private Long ownerId;

    public UpdateProjectRequestDTO() {}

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

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
