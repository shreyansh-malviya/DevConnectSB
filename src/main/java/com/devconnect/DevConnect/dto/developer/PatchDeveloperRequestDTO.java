package com.devconnect.DevConnect.dto.developer;

import java.util.List;

/**
 * Partial-update (PATCH) contract for Developer. Every field is optional.
 *
 * Semantics (documented per the lab's requirement to define PATCH behaviour):
 *   - A field OMITTED from the JSON body            -> left unchanged.
 *   - A field present with a non-null value          -> overwrites the existing value.
 *   - A field present but explicitly set to JSON null -> also left unchanged.
 *
 * Plain POJO deserialization cannot distinguish "omitted" from "present-but-null"
 * (both land here as a null Java field), so this DTO intentionally treats them
 * identically: null never clears a value. This keeps required business fields
 * (email, phoneNumber, bio, ...) safe from being accidentally wiped out by a
 * PATCH, which is the behaviour this lab's data model calls for (there is no
 * use case here for clearing name/email/phone to blank). The one field where a
 * real "clear this" use case could exist is city, which is accepted here as
 * best-effort: sending city as an empty string "" clears it, since "" and
 * "omitted" ARE distinguishable (empty string is a non-null value).
 */
public class PatchDeveloperRequestDTO {

    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String city;
    private List<String> skills;
    private Double yearsOfExperience;
    private String linkedInUrl;
    private String githubUrl;

    public PatchDeveloperRequestDTO() {}

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }
}
