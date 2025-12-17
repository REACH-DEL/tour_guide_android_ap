package com.example.tourplaceapp.api.models;

import com.google.gson.annotations.SerializedName;

public class SearchResult {
    @SerializedName("placeId")
    private String placeId;
    
    @SerializedName("placeName")
    private String placeName;

    public String getPlaceId() {
        return placeId;
    }

    public void setPlaceId(String placeId) {
        this.placeId = placeId;
    }

    public String getPlaceName() {
        return placeName;
    }

    public void setPlaceName(String placeName) {
        this.placeName = placeName;
    }
}

