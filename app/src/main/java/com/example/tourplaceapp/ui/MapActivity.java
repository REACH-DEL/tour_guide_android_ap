package com.example.tourplaceapp.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.TextView;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.example.tourplaceapp.R;
import com.example.tourplaceapp.api.ApiClient;
import com.example.tourplaceapp.api.ApiService;
import com.example.tourplaceapp.data.Place;
import com.example.tourplaceapp.utils.LocationHelper;
import com.example.tourplaceapp.utils.PlaceConverter;
import com.example.tourplaceapp.utils.TokenManager;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationClient;
    private ApiService apiService;
    private TokenManager tokenManager;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;
    private List<Place> places = new ArrayList<>();
    private Marker currentLocationMarker;
    private List<Marker> placeMarkers = new ArrayList<>();
    private View infoCard;
    private TextView tvInfoTitle;
    private TextView tvInfoDescription;
    private Button btnInfoDetails;
    private ImageView ivInfoImage;
    private TextView tvLocationStatus;
    private View locationChip;
    private ImageView btnRecenter;
    private LatLng lastKnownLocation;
    private Place selectedPlace;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Initialize ApiClient
        ApiClient.initialize(this);
        apiService = ApiClient.getApiService();
        tokenManager = new TokenManager(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        
        // Info card overlay
        infoCard = findViewById(R.id.map_info_card);
        tvInfoTitle = findViewById(R.id.tv_info_title);
        tvInfoDescription = findViewById(R.id.tv_info_description);
        btnInfoDetails = findViewById(R.id.btn_info_details);
        ivInfoImage = findViewById(R.id.iv_info_image);
        tvLocationStatus = findViewById(R.id.tv_location_status);
        locationChip = findViewById(R.id.btn_location_chip);
        btnRecenter = findViewById(R.id.btn_recenter);

        setupBottomNavigation();
        setupTopBar();
        
        // Check if Google Play Services is available
        if (!isGooglePlayServicesAvailable()) {
            Toast.makeText(this, "Google Play Services is not available. Map may not work properly.", Toast.LENGTH_LONG).show();
        }
        
        // Initialize map asynchronously with delay to prevent ANR
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            initializeMap();
        }, 100); // Small delay to let UI render first
        
        // Request location permission (non-blocking)
        requestLocationPermission();
        
        // Fetch places immediately (doesn't depend on map)
        fetchPlaces();
    }
    
    private boolean isGooglePlayServicesAvailable() {
        GoogleApiAvailability apiAvailability = GoogleApiAvailability.getInstance();
        int resultCode = apiAvailability.isGooglePlayServicesAvailable(this);
        return resultCode == ConnectionResult.SUCCESS;
    }
    
    private void initializeMap() {
        try {
            SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.map_fragment);
            if (mapFragment != null) {
                mapFragment.getMapAsync(this);
            } else {
                Toast.makeText(this, "Map fragment not found", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error initializing map: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    @Override
    public void onMapReady(GoogleMap map) {
        try {
            googleMap = map;
            
            if (googleMap == null) {
                Toast.makeText(this, "Google Map is null", Toast.LENGTH_SHORT).show();
                return;
            }
            
            // Enable zoom controls
            googleMap.getUiSettings().setZoomControlsEnabled(false); // Hide default controls for cleaner look
            googleMap.getUiSettings().setMyLocationButtonEnabled(false); // Use custom button
            googleMap.getUiSettings().setCompassEnabled(false);
            googleMap.getUiSettings().setMapToolbarEnabled(false);
            applyMapPadding();
            
            // Apply a lighter, cleaner map style (optional - can be customized)
            try {
                googleMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
            } catch (Exception e) {
                // Ignore
            }
            
            // Set default location (Phnom Penh, Cambodia) as fallback - with delay to prevent blocking
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                try {
                    LatLng defaultLocation = new LatLng(11.5564, 104.9282);
                    googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10f));
                } catch (Exception e) {
                    // Ignore
                }
            }, 100);
            
            // Request location permission if not granted
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED) {
                try {
                    googleMap.setMyLocationEnabled(true);
                    // Get location asynchronously - don't block
                    getCurrentLocation();
                } catch (SecurityException e) {
                    // Location permission error - continue without location
                }
            }
            
            // Dismiss info card when tapping on map
            googleMap.setOnMapClickListener(latLng -> hideInfoCard());

            // Display places that were already fetched - with delay to prevent ANR
            if (!places.isEmpty()) {
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    displayPlacesOnMap();
                }, 300);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error setting up map: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void requestLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    private void setupTopBar() {
        if (locationChip != null) {
            locationChip.setOnClickListener(v -> {
                requestLocationPermission();
                getCurrentLocation();
            });
        }

        if (btnRecenter != null) {
            btnRecenter.setOnClickListener(v -> {
                if (lastKnownLocation != null && googleMap != null) {
                    googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(lastKnownLocation, 13f));
                } else {
                    Toast.makeText(MapActivity.this, "Fetching your location...", Toast.LENGTH_SHORT).show();
                    getCurrentLocation();
                }
            });
        }
    }

    private void applyMapPadding() {
        if (googleMap == null) return;
        int top = dpToPx(100); // Top bar height + margin
        int bottom = dpToPx(200); // account for gradient + nav + card
        int side = dpToPx(0); // No side padding for full-width map
        googleMap.setPadding(side, top, side, bottom);
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (googleMap != null) {
                    try {
                        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
                                == PackageManager.PERMISSION_GRANTED) {
                            googleMap.setMyLocationEnabled(true);
                            getCurrentLocation();
                        }
                    } catch (SecurityException e) {
                        // Permission error - continue without location
                    }
                }
            }
            // Don't show error toast - map works without location permission
        }
    }

    private void getCurrentLocation() {
        // Use FusedLocationProviderClient directly with timeout
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        
        try {
            fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null && googleMap != null) {
                        // Callback is already on main thread
                        try {
                            LatLng currentLocation = new LatLng(location.getLatitude(), location.getLongitude());
                            lastKnownLocation = currentLocation;
                            updateLocationStatus("Nearby • live");
                            
                            // Remove previous current location marker if exists
                            if (currentLocationMarker != null) {
                                currentLocationMarker.remove();
                            }
                            
                            // Add marker for current location
                            currentLocationMarker = googleMap.addMarker(new MarkerOptions()
                                    .position(currentLocation)
                                    .title("Your Location")
                                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE)));
                            
                            // Move camera to current location
                            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 12f));
                        } catch (Exception e) {
                            // Ignore errors - map will use default location
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    // Location failed - continue with default location, don't show error
                    updateLocationStatus("Location unavailable");
                });
        } catch (SecurityException e) {
            // Permission issue - continue without location
        }
    }

    private void fetchPlaces() {
        // Token is automatically added by interceptor if available
        Call<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>> call = 
                apiService.getAllPlaces("all");

        call.enqueue(new Callback<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>>() {
            @Override
            public void onResponse(Call<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>> call,
                    Response<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getPayload() != null) {
                        places = PlaceConverter.apiPlacesToPlaces(apiResponse.getPayload());
                        // Display places if map is ready, otherwise wait for onMapReady
                        if (googleMap != null) {
                            displayPlacesOnMap();
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<com.example.tourplaceapp.api.models.ApiResponse<List<com.example.tourplaceapp.api.models.ApiPlace>>> call, Throwable t) {
                Toast.makeText(MapActivity.this, "Failed to load places", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayPlacesOnMap() {
        if (googleMap == null) return;

        // Run on background thread to prepare data, then update UI on main thread
        new Thread(() -> {
            // Prepare marker data off main thread
            List<Place> validPlaces = new ArrayList<>();
            for (Place place : places) {
                if (place.getLatitude() != 0.0 && place.getLongitude() != 0.0) {
                    validPlaces.add(place);
                }
            }
            
            // Update UI on main thread, but batch the marker additions
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    // Clear existing place markers
                    for (Marker marker : placeMarkers) {
                        marker.remove();
                    }
                    placeMarkers.clear();

                    // Set marker click listener first (show info card instead of direct open)
                    googleMap.setOnMarkerClickListener(marker -> {
                        if (marker.getTag() != null && marker.getTag() instanceof Place) {
                            Place place = (Place) marker.getTag();
                            showInfoCard(place);
                            return true;
                        }
                        return false;
                    });
                    
                    // Add markers in batches to prevent ANR
                    addMarkersInBatches(validPlaces, 0);
                } catch (Exception e) {
                    // Ignore errors to prevent ANR
                }
            });
        }).start();
    }
    
    private void addMarkersInBatches(List<Place> validPlaces, int startIndex) {
        if (googleMap == null || startIndex >= validPlaces.size()) {
            return;
        }
        
        // Add 10 markers at a time, then schedule next batch
        int batchSize = 10;
        int endIndex = Math.min(startIndex + batchSize, validPlaces.size());
        
        for (int i = startIndex; i < endIndex; i++) {
            Place place = validPlaces.get(i);
            try {
                LatLng placeLocation = new LatLng(place.getLatitude(), place.getLongitude());
                Marker marker = googleMap.addMarker(new MarkerOptions()
                        .position(placeLocation)
                        .title(place.getName())
                        .snippet(place.getDescription())
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));
                
                if (marker != null) {
                    marker.setTag(place);
                    placeMarkers.add(marker);
                }
            } catch (Exception e) {
                // Skip this marker if there's an error
            }
        }
        
        // Schedule next batch if there are more markers
        if (endIndex < validPlaces.size()) {
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                addMarkersInBatches(validPlaces, endIndex);
            }, 50); // Small delay between batches
        }
    }

    private void showInfoCard(Place place) {
        selectedPlace = place;
        if (infoCard == null || tvInfoTitle == null || tvInfoDescription == null || btnInfoDetails == null) {
            return;
        }

        tvInfoTitle.setText(place.getName() != null ? place.getName() : "Place");
        String desc = place.getDescription() != null ? place.getDescription() : "Tap to view details";
        if (desc.length() > 80) {
            desc = desc.substring(0, 80) + "...";
        }
        tvInfoDescription.setText(desc);

        if (ivInfoImage != null) {
            Glide.with(this)
                    .load(place.getImageUrl())
                    .placeholder(R.drawable.placeholder_image)
                    .error(R.drawable.placeholder_image)
                    .into(ivInfoImage);
        }

        btnInfoDetails.setOnClickListener(v -> {
            Intent intent = new Intent(MapActivity.this, PlaceDetailActivity.class);
            intent.putExtra("place", place);
            startActivity(intent);
        });

        if (infoCard.getVisibility() != View.VISIBLE) {
            infoCard.setAlpha(0f);
            infoCard.setTranslationY(dpToPx(8));
            infoCard.setVisibility(View.VISIBLE);
            infoCard.animate()
                    .alpha(1f)
                    .translationY(0)
                    .setDuration(180)
                    .start();
        } else {
            infoCard.animate()
                    .alpha(1f)
                    .translationY(0)
                    .setDuration(120)
                    .start();
        }
    }

    private void hideInfoCard() {
        if (infoCard != null && infoCard.getVisibility() == View.VISIBLE) {
            infoCard.animate()
                    .alpha(0f)
                    .translationY(dpToPx(8))
                    .setDuration(140)
                    .withEndAction(() -> infoCard.setVisibility(View.GONE))
                    .start();
        }
        selectedPlace = null;
    }

    private void updateLocationStatus(String text) {
        if (tvLocationStatus != null && text != null) {
            tvLocationStatus.setText(text);
        }
    }

    private void setupBottomNavigation() {
        ImageView ivHome = findViewById(R.id.iv_home);
        ImageView ivFavorites = findViewById(R.id.iv_favorites);
        ImageView ivMap = findViewById(R.id.iv_map);
        ImageView ivProfile = findViewById(R.id.iv_profile);

        // Set map as selected - icons and text are already styled in layout

        ivHome.setOnClickListener(v -> {
            Intent intent = new Intent(MapActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
            overridePendingTransition(0, 0);
        });

        ivFavorites.setOnClickListener(v -> {
            Intent intent = new Intent(MapActivity.this, FavoritesActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });

        ivMap.setOnClickListener(v -> {
            // Already on map screen
        });

        ivProfile.setOnClickListener(v -> {
            Intent intent = new Intent(MapActivity.this, ProfileActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Ensure correct tab is selected
        setupBottomNavigation();
    }
}

