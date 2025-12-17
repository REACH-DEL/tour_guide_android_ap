package com.example.tourplaceapp.data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Place implements Serializable {
    private String id;
    private String name;
    private String nameKh;
    private String address;
    private String addressKh;
    private String distance;
    private String city;
    private String cityKh;
    private String imageUrl;
    private String description;
    private String descriptionKh;
    private double latitude;
    private double longitude;
    private boolean isFavorite;
    private List<String> additionalImages = new ArrayList<>();

    public Place() {
    }

    public Place(String id, String name, String nameKh, String address, String addressKh,
                 String distance, String city, String cityKh, String imageUrl,
                 String description, String descriptionKh, double latitude, double longitude,
                 List<String> additionalImages) {
        this.id = id;
        this.name = name;
        this.nameKh = nameKh;
        this.address = address;
        this.addressKh = addressKh;
        this.distance = distance;
        this.city = city;
        this.cityKh = cityKh;
        this.imageUrl = imageUrl;
        this.description = description;
        this.descriptionKh = descriptionKh;
        this.latitude = latitude;
        this.longitude = longitude;
        this.isFavorite = false;
        if (additionalImages != null) {
            this.additionalImages = additionalImages;
        }
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getNameKh() { return nameKh; }
    public void setNameKh(String nameKh) { this.nameKh = nameKh; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getAddressKh() { return addressKh; }
    public void setAddressKh(String addressKh) { this.addressKh = addressKh; }

    public String getDistance() { return distance; }
    public void setDistance(String distance) { this.distance = distance; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getCityKh() { return cityKh; }
    public void setCityKh(String cityKh) { this.cityKh = cityKh; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDescriptionKh() { return descriptionKh; }
    public void setDescriptionKh(String descriptionKh) { this.descriptionKh = descriptionKh; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }

    public List<String> getAdditionalImages() {
        return additionalImages;
    }

    public void setAdditionalImages(List<String> additionalImages) {
        this.additionalImages = additionalImages != null ? additionalImages : new ArrayList<>();
    }
}

