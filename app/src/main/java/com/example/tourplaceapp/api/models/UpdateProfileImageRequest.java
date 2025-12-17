package com.example.tourplaceapp.api.models;

public class UpdateProfileImageRequest {
    private String profileImageUrl;

    public UpdateProfileImageRequest(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }
}
