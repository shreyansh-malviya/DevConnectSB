package com.devconnect.DevConnect.dto.project;

/**
 * Partial-update (PATCH) contract for Project. Every field is optional.
 *
 * Semantics (same convention as PatchDeveloperRequestDTO):
 *   - A field OMITTED from the JSON body            -> left unchanged.
 *   - A field present but explicitly JSON null       -> also left unchanged
 *     (plain POJO deserialization cannot tell "omitted" apart from
 *     "present-but-null", so both are treated identically here).
 *   - A field present with a non-null value          -> overwrites the
 *     existing value.
 *
 * Unlike Developer's city, there is no field on Project with a genuine
 * "clear it back to blank" use case (title/description/status/ownerId are
 * all mandatory on the entity), so there is no empty-string-as-clear-signal
 * exception here — every field is a plain overwrite-if-present case.
 */
public class PatchProjectRequestDTO {

    private String title;
    private String description;
    private String status;
    private Long ownerId;

    public PatchProjectRequestDTO() {}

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
