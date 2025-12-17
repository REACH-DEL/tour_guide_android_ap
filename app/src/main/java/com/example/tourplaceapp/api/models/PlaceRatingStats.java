package com.example.tourplaceapp.api.models;

public class PlaceRatingStats {
    private String placeId;
    private String placeName;
    private Double averageRating;
    private Long totalReviews;
    private Long ratingCount1;
    private Long ratingCount2;
    private Long ratingCount3;
    private Long ratingCount4;
    private Long ratingCount5;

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

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public Long getTotalReviews() {
        return totalReviews;
    }

    public void setTotalReviews(Long totalReviews) {
        this.totalReviews = totalReviews;
    }

    public Long getRatingCount1() {
        return ratingCount1;
    }

    public void setRatingCount1(Long ratingCount1) {
        this.ratingCount1 = ratingCount1;
    }

    public Long getRatingCount2() {
        return ratingCount2;
    }

    public void setRatingCount2(Long ratingCount2) {
        this.ratingCount2 = ratingCount2;
    }

    public Long getRatingCount3() {
        return ratingCount3;
    }

    public void setRatingCount3(Long ratingCount3) {
        this.ratingCount3 = ratingCount3;
    }

    public Long getRatingCount4() {
        return ratingCount4;
    }

    public void setRatingCount4(Long ratingCount4) {
        this.ratingCount4 = ratingCount4;
    }

    public Long getRatingCount5() {
        return ratingCount5;
    }

    public void setRatingCount5(Long ratingCount5) {
        this.ratingCount5 = ratingCount5;
    }
}

