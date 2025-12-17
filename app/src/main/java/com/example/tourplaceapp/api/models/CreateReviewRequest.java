package com.example.tourplaceapp.api.models;

public class CreateReviewRequest {
    private String placeId;
    private Integer rating;
    private String comment;

    public CreateReviewRequest(String placeId, Integer rating, String comment) {
        this.placeId = placeId;
        this.rating = rating;
        this.comment = comment;
    }

    public String getPlaceId() {
        return placeId;
    }

    public void setPlaceId(String placeId) {
        this.placeId = placeId;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}

