package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Create (POST) contract for Project. The owner is referenced by id only —
 * the service layer resolves ownerId to a persisted Developer via
 * DeveloperRepository before assigning the relationship; the Developer
 * entity itself never appears in a request/response body.
 */
public class CreateProjectRequestDTO {

    @NotBlank(message = "Title is required and must not be blank")
    private String title;

    @NotBlank(message = "Description is required and must not be blank")
    private String description;

    /**
     * Optional. One of OPEN / IN_PROGRESS / COMPLETED / CANCELLED
     * (case-insensitive). Defaults to OPEN in the service layer when omitted.
     */
    private String status;

    @NotNull(message = "ownerId is required — a project must have an owning developer")
    private Long ownerId;

    public CreateProjectRequestDTO() {}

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
