package com.example.tourplaceapp.api.models;

import com.google.gson.annotations.SerializedName;

public class CreateSearchHistoryRequest {
    @SerializedName("placeId")
    private String placeId;

    public CreateSearchHistoryRequest(String placeId) {
        this.placeId = placeId;
    }

    public String getPlaceId() {
        return placeId;
    }

    public void setPlaceId(String placeId) {
        this.placeId = placeId;
    }
}

