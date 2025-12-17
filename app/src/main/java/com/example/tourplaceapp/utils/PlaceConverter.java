package com.example.tourplaceapp.utils;

import com.example.tourplaceapp.api.models.ApiPlace;
import com.example.tourplaceapp.api.models.SearchResult;
import com.example.tourplaceapp.data.Place;
import java.util.ArrayList;
import java.util.List;

public class PlaceConverter {
    
    public static Place apiPlaceToPlace(ApiPlace apiPlace) {
        Place place = new Place();
        place.setId(apiPlace.getPlaceId());
        place.setName(apiPlace.getPlaceName());
        place.setNameKh(apiPlace.getPlaceName()); // Assuming same for now
        place.setAddress(""); // API doesn't provide address
        place.setAddressKh(""); // API doesn't provide address
        place.setDistance(null);
        place.setCity(""); // API doesn't provide city
        place.setCityKh(""); // API doesn't provide city
        place.setImageUrl(apiPlace.getMainImage() != null ? apiPlace.getMainImage() : "");
        place.setDescription(apiPlace.getDescription() != null ? apiPlace.getDescription() : "");
        place.setDescriptionKh(apiPlace.getDescription() != null ? apiPlace.getDescription() : "");
        place.setLatitude(apiPlace.getLat());
        place.setLongitude(apiPlace.getLongitude());
        place.setFavorite(apiPlace.getIsFavorite() != null && apiPlace.getIsFavorite());
        place.setAdditionalImages(apiPlace.getAdditionalImages());
        
        return place;
    }
    
    public static List<Place> apiPlacesToPlaces(List<ApiPlace> apiPlaces) {
        List<Place> places = new ArrayList<>();
        if (apiPlaces != null) {
            for (ApiPlace apiPlace : apiPlaces) {
                places.add(apiPlaceToPlace(apiPlace));
            }
        }
        return places;
    }
    
    public static Place fromSearchResult(SearchResult searchResult) {
        if (searchResult == null) {
            return null;
        }
        
        Place place = new Place();
        place.setId(searchResult.getPlaceId());
        place.setName(searchResult.getPlaceName());
        place.setNameKh(searchResult.getPlaceName());
        // SearchResult only has placeId and placeName, so we set defaults for other fields
        place.setAddress("");
        place.setAddressKh("");
        place.setDistance(null);
        place.setCity("");
        place.setCityKh("");
        place.setImageUrl("");
        place.setDescription("");
        place.setDescriptionKh("");
        place.setLatitude(0.0);
        place.setLongitude(0.0);
        place.setFavorite(false);
        
        return place;
    }
}

