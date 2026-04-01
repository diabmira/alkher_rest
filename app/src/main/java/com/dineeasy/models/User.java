package com.dineeasy.models;

import com.google.firebase.Timestamp;

public class User {
    private String uid;
    private String name;
    private String phone;
    private String role;
    private String profileImageUrl;
    private Timestamp createdAt;

    public User() {}

    public User(String uid, String name, String phone, String role, String profileImageUrl, Timestamp createdAt) {
        this.uid = uid;
        this.name = name;
        this.phone = phone;
        this.role = role;
        this.profileImageUrl = profileImageUrl;
        this.createdAt = createdAt;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getProfileImageUrl() { return profileImageUrl; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
