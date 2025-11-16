package com.example.pocketlaw;

import java.io.Serializable;
import java.util.List;

public class LegalAdvisor implements Serializable {
    private String fullName;
    private String institution;
    private String phone;
    private String qualification;
    private String specialization;
    private String workplace;
    private String barCouncilNumber;
    private String email;
    private String experience;
    private String studiedAt;
    private String cityState;
    private String status;           // ✅ New field
    private List<String> languages;  // ✅ New field
    private String userId;   // Firestore doc ID or advisor UID

    private String profilePicUri;  // <-- new field

    public LegalAdvisor() {} // Needed for Firestore

    // Getters & Setters
    public String getFullName() { return fullName; }
    public String getSpecialization() { return specialization; }
    public String getInstitution() { return institution; }
    public String getPhone() { return phone; }
    public String getQualification() { return qualification; }
    public String getWorkplace() { return workplace; }
    public String getBarCouncilNumber() { return barCouncilNumber; }
    public String getEmail() { return email; }
    public String getExperience() { return experience; }
    public String getStudiedAt() { return studiedAt; }
    public String getCityState() { return cityState; }
    public String getStatus() { return status; }
    public String getUserId() {
        return userId;
    }
    public String getProfilePicUri() { return profilePicUri; }  // <-- getter
    public void setStatus(String status) { this.status = status; }

    public List<String> getLanguages() { return languages; }
    public void setLanguages(List<String> languages) { this.languages = languages; }
    public void setUserId(String userId) {
        this.userId = userId;
    }
    public void setProfilePicUri(String profilePicUri) { this.profilePicUri = profilePicUri; }  // <-- setter
}
