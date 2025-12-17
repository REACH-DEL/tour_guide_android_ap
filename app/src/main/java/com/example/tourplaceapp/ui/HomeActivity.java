package com.example.tourplaceapp.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourplaceapp.R;
import com.example.tourplaceapp.adapters.PopularPlacesAdapter;
import com.example.tourplaceapp.adapters.NearYouAdapter;
import com.example.tourplaceapp.api.ApiService;
import com.example.tourplaceapp.api.ApiClient;
import com.example.tourplaceapp.data.Place;
import com.example.tourplaceapp.utils.BottomNavigationHelper;
import com.example.tourplaceapp.utils.LocationHelper;
import com.example.tourplaceapp.utils.PlaceConverter;
import com.example.tourplaceapp.utils.TokenManager;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeActivity extends AppCompatActivity {

    private RecyclerView popularPlacesRecyclerView;
    private RecyclerView nearYouRecyclerView;
    private PopularPlacesAdapter popularPlacesAdapter;
    private NearYouAdapter nearYouAdapter;
    private ApiService apiService;
    private TokenManager tokenManager;
    private List<Place> allPlaces = new ArrayList<>();
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;
    private double currentLatitude = 0.0;
    private double currentLongitude = 0.0;
    private TextView tvHomeTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Initialize ApiClient with context for token interceptor
        ApiClient.initialize(this);

        apiService = ApiClient.getApiService();
        tokenManager = new TokenManager(this);

        tvHomeTitle = findViewById(R.id.tv_home_title);
        
        setupRecyclerViews();
        setupBottomNavigation();
        setupSearchField();
        fetchUserProfile();
        requestLocationPermission();
    }

    private void requestLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            // Request permission
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            // Permission already granted, get location
            getCurrentLocation();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, get location
                getCurrentLocation();
            } else {
                // Permission denied, fetch all places without location
                Toast.makeText(this, "Location permission denied. Showing all places.", Toast.LENGTH_SHORT).show();
                fetchPlaces();
            }
        }
    }

    private void getCurrentLocation() {
        LocationHelper.getCurrentLocation(this, new LocationHelper.LocationCallback() {
            @Override
            public void onLocationReceived(double latitude, double longitude) {
                currentLatitude = latitude;
                currentLongitude = longitude;
                // Fetch nearby places using location
                fetchNearbyPlaces(latitude, longitude);
            }

            @Override
            public void onLocationError(String error) {
                Toast.makeText(HomeActivity.this, error, Toast.LENGTH_SHORT).show();
                // Fallback to fetching all places
                fetchPlaces();
            }
        });
    }

    private void fetchNearbyPlaces(double latitude, double longitude) {
        // Token is automatically added by interceptor if available
        Call<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>> call =
                apiService.getNearbyPlaces(latitude, longitude, 10); // Default limit of 10

        call.enqueue(new Callback<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>>() {
            @Override
            public void onResponse(Call<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>> call,
                    Response<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getPayload() != null) {
                        allPlaces = PlaceConverter.apiPlacesToPlaces(apiResponse.getPayload());

                        // Check favorite status for all places if user is logged in
                        if (tokenManager.isLoggedIn()) {
                            checkFavoritesStatus();
                        } else {
                            // Update UI without checking favorites
                            updatePlacesUI();
                        }
                    } else {
                        // If nearby places fails, fallback to all places
                        fetchPlaces();
                    }
                } else {
                    // If nearby places fails, fallback to all places
                    fetchPlaces();
                }
            }

            @Override
            public void onFailure(Call<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>> call, Throwable t) {
                // If nearby places fails, fallback to all places
                Toast.makeText(HomeActivity.this, "Failed to get nearby places. Showing all places.", Toast.LENGTH_SHORT).show();
                fetchPlaces();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Ensure home tab is selected when returning to this activity
        setupBottomNavigation();
    }

    private void setupSearchField() {
        // After UI update, search container is a pill layout with a TextView placeholder
        View tilSearch = findViewById(R.id.til_search);
        TextView etSearch = findViewById(R.id.et_search);

        View.OnClickListener launchSearch = v -> {
            Intent intent = new Intent(HomeActivity.this, SearchActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_up, android.R.anim.fade_out);
        };

        tilSearch.setOnClickListener(launchSearch);
        etSearch.setOnClickListener(launchSearch);
    }


    private void setupRecyclerViews() {
        popularPlacesRecyclerView = findViewById(R.id.rv_popular_places);
        popularPlacesRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        popularPlacesAdapter = new PopularPlacesAdapter(new ArrayList<>(), place -> {
            Intent intent = new Intent(HomeActivity.this, PlaceDetailActivity.class);
            intent.putExtra("place", place);
            startActivity(intent);
        });

        popularPlacesRecyclerView.setAdapter(popularPlacesAdapter);

        nearYouRecyclerView = findViewById(R.id.rv_near_you);
        nearYouRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        nearYouAdapter = new NearYouAdapter(new ArrayList<>(), place -> {
            Intent intent = new Intent(HomeActivity.this, PlaceDetailActivity.class);
            intent.putExtra("place", place);
            startActivity(intent);
        });

        nearYouRecyclerView.setAdapter(nearYouAdapter);
    }

    private void toggleFavorite(Place place, int position, boolean isPopularPlace) {
        if (!tokenManager.isLoggedIn()) {
            Toast.makeText(this, "Please login to add favorites", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!tokenManager.isLoggedIn()) return;

        boolean isFavorite = place.isFavorite();

        if (isFavorite) {
            // Remove favorite
            // Token is automatically added by interceptor
            Call<com.example.tourplaceapp.api.models.ApiResponse<Void>> call = apiService.removeFavorite(place.getId());
            call.enqueue(new Callback<com.example.tourplaceapp.api.models.ApiResponse<Void>>() {
                @Override
                public void onResponse(Call<com.example.tourplaceapp.api.models.ApiResponse<Void>> call, Response<com.example.tourplaceapp.api.models.ApiResponse<Void>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        place.setFavorite(false);
                        // Update the adapter to reflect the change
                        if (isPopularPlace) {
                            popularPlacesAdapter.notifyItemChanged(position);
                        } else {
                            nearYouAdapter.notifyItemChanged(position);
                        }
                    } else {
                        Toast.makeText(HomeActivity.this, "Failed to remove favorite", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<com.example.tourplaceapp.api.models.ApiResponse<Void>> call, Throwable t) {
                    Toast.makeText(HomeActivity.this, "Network error", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // Add favorite
            // Token is automatically added by interceptor
            Call<com.example.tourplaceapp.api.models.ApiResponse<Object>> call = apiService.addFavorite(place.getId());
            call.enqueue(new Callback<com.example.tourplaceapp.api.models.ApiResponse<Object>>() {
                @Override
                public void onResponse(Call<com.example.tourplaceapp.api.models.ApiResponse<Object>> call, Response<com.example.tourplaceapp.api.models.ApiResponse<Object>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        place.setFavorite(true);
                        // Update the adapter to reflect the change
                        if (isPopularPlace) {
                            popularPlacesAdapter.notifyItemChanged(position);
                        } else {
                            nearYouAdapter.notifyItemChanged(position);
                        }
                    } else {
                        Toast.makeText(HomeActivity.this, "Failed to add favorite", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<com.example.tourplaceapp.api.models.ApiResponse<Object>> call, Throwable t) {
                    Toast.makeText(HomeActivity.this, "Network error", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void fetchPlaces() {
        // Token is automatically added by interceptor if available
        Call<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>> call = apiService.getAllPlaces("all");

        call.enqueue(new Callback<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>>() {
            @Override
            public void onResponse(Call<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>> call, Response<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getPayload() != null) {
                        allPlaces = PlaceConverter.apiPlacesToPlaces(apiResponse.getPayload());

                        // Check favorite status for all places if user is logged in
                        if (tokenManager.isLoggedIn()) {
                            checkFavoritesStatus();
                        } else {
                            // Update UI without checking favorites
                            updatePlacesUI();
                        }
                    }
                } else {
                    Toast.makeText(HomeActivity.this, "Failed to load places", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>> call, Throwable t) {
                Toast.makeText(HomeActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkFavoritesStatus() {
        if (!tokenManager.isLoggedIn() || allPlaces.isEmpty()) {
            updatePlacesUI();
            return;
        }

        // Fetch all favorites at once and match with places
        // Token is automatically added by interceptor
        Call<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>> call = apiService.getFavorites();
        call.enqueue(new Callback<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>>() {
            @Override
            public void onResponse(Call<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>> call, Response<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<com.example.tourplaceapp.api.models.ApiPlace> favoritePlaces = response.body().getPayload();
                    if (favoritePlaces != null) {
                        // Create a set of favorite place IDs
                        java.util.Set<String> favoritePlaceIds = new java.util.HashSet<>();
                        for (com.example.tourplaceapp.api.models.ApiPlace apiPlace : favoritePlaces) {
                            if (apiPlace.getPlaceId() != null) {
                                favoritePlaceIds.add(apiPlace.getPlaceId());
                            }
                        }

                        // Mark places as favorite if they're in the favorites list
                        for (Place place : allPlaces) {
                            place.setFavorite(favoritePlaceIds.contains(place.getId()));
                        }
                    }
                }
                // Update UI regardless of success/failure
                updatePlacesUI();
            }

            @Override
            public void onFailure(Call<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>> call, Throwable t) {
                // On failure, just update UI without favorite status
                updatePlacesUI();
            }
        });
    }

    private void updatePlacesUI() {
        // Update popular places (first 5)
        List<Place> popularPlaces = allPlaces.size() > 5 ? allPlaces.subList(0, 5) : allPlaces;
        popularPlacesAdapter.updatePlaces(popularPlaces);

        // Update near you (all places)
        nearYouAdapter.updatePlaces(allPlaces);
    }

    private void setupBottomNavigation() {
        ImageView ivHome = findViewById(R.id.iv_home);
        ImageView ivFavorites = findViewById(R.id.iv_favorites);
        ImageView ivMap = findViewById(R.id.iv_map);
        ImageView ivProfile = findViewById(R.id.iv_profile);

        // Set home as selected (icon and text are already styled in layout)
        // No need to update since we're already on home screen

        ivHome.setOnClickListener(v -> {
            // Already on home screen, do nothing
        });

        ivFavorites.setOnClickListener(v -> {
            // Navigate to FavoritesActivity
            Intent intent = new Intent(HomeActivity.this, FavoritesActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });

        ivMap.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, MapActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });

        ivProfile.setOnClickListener(v -> {
            // Navigate to ProfileActivity
            Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0); // No animation for smoother transition
        });
    }

    private void fetchUserProfile() {
        if (!tokenManager.isLoggedIn()) {
            // If not logged in, show default greeting
            updateGreeting(null);
            return;
        }

        // Token is automatically added by interceptor
        Call<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.AuthResponse.User>> call = apiService.getProfile();
        call.enqueue(new Callback<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.AuthResponse.User>>() {
            @Override
            public void onResponse(Call<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.AuthResponse.User>> call,
                    Response<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.AuthResponse.User>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    com.example.tourplaceapp.api.models.AuthResponse.User user = response.body().getPayload();
                    if (user != null && user.getFullName() != null) {
                        updateGreeting(user.getFullName());
                    } else {
                        updateGreeting(null);
                    }
                } else {
                    updateGreeting(null);
                }
            }

            @Override
            public void onFailure(Call<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.AuthResponse.User>> call, Throwable t) {
                // On failure, show default greeting
                updateGreeting(null);
            }
        });
    }

    private void updateGreeting(String userName) {
        String greeting = getTimeBasedGreeting();
        String displayText;
        
        if (userName != null && !userName.trim().isEmpty()) {
            // Extract first name if full name contains space
            String firstName = userName;
            if (userName.contains(" ")) {
                firstName = userName.substring(0, userName.indexOf(" "));
            }
            displayText = greeting + ", " + firstName;
        } else {
            displayText = greeting;
        }
        
        if (tvHomeTitle != null) {
            tvHomeTitle.setText(displayText);
        }
    }

    private String getTimeBasedGreeting() {
        Calendar calendar = Calendar.getInstance();
        int hourOfDay = calendar.get(Calendar.HOUR_OF_DAY);

        if (hourOfDay >= 5 && hourOfDay < 12) {
            return "Good morning";
        } else if (hourOfDay >= 12 && hourOfDay < 17) {
            return "Good afternoon";
        } else if (hourOfDay >= 17 && hourOfDay < 21) {
            return "Good evening";
        } else {
            return "Good night";
        }
    }
}

