package com.example.tourplaceapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourplaceapp.R;
import com.example.tourplaceapp.adapters.NearYouAdapter;
import com.example.tourplaceapp.api.ApiClient;
import com.example.tourplaceapp.api.ApiService;
import com.example.tourplaceapp.api.models.ApiPlace;
import com.example.tourplaceapp.api.models.ApiResponse;
import com.example.tourplaceapp.data.Place;
import com.example.tourplaceapp.utils.PlaceConverter;
import com.example.tourplaceapp.utils.TokenManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FavoritesActivity extends AppCompatActivity {

    private RecyclerView rvFavorites;
    private ProgressBar progressBar;
    private TextView tvEmptyState;
    private View llEmptyState;
    private NearYouAdapter favoritesAdapter;
    private ApiService apiService;
    private TokenManager tokenManager;
    private List<Place> favoritesList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        // Initialize ApiClient
        ApiClient.initialize(this);
        apiService = ApiClient.getApiService();
        tokenManager = new TokenManager(this);

        initViews();
        setupRecyclerView();
        setupBottomNavigation();
        loadFavorites();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload favorites when returning to this screen
        loadFavorites();
        // Ensure favorites tab is selected
        setupBottomNavigation();
    }

    private void initViews() {
        rvFavorites = findViewById(R.id.rv_favorites);
        progressBar = findViewById(R.id.progress_bar);
        tvEmptyState = findViewById(R.id.tv_empty_state);
        llEmptyState = findViewById(R.id.ll_empty_state);
    }

    private void setupRecyclerView() {
        favoritesAdapter = new NearYouAdapter(new ArrayList<>(), place -> {
            // Navigate to place details
            Intent intent = new Intent(FavoritesActivity.this, PlaceDetailActivity.class);
            intent.putExtra("place", place);
            startActivity(intent);
        });
        
        // Override favorite click to remove from favorites
        favoritesAdapter.setOnFavoriteClickListener((place, position) -> {
            removeFavorite(place, position);
        });
        
        rvFavorites.setLayoutManager(new LinearLayoutManager(this));
        rvFavorites.setAdapter(favoritesAdapter);
    }
    
    private void removeFavorite(Place place, int position) {
        if (!tokenManager.isLoggedIn()) {
            Toast.makeText(this, "Please login to manage favorites", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!tokenManager.isLoggedIn()) return;

        // Token is automatically added by interceptor
        Call<ApiResponse<Void>> call = apiService.removeFavorite(place.getId());
        call.enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    // Remove from list by finding the place
                    favoritesList.removeIf(p -> p.getId().equals(place.getId()));
                    favoritesAdapter.updatePlaces(favoritesList);
                    
                    if (favoritesList.isEmpty()) {
                        llEmptyState.setVisibility(View.VISIBLE);
                        tvEmptyState.setText("No favorites yet\nStart exploring and add places you love!");
                    } else {
                        llEmptyState.setVisibility(View.GONE);
                    }
                    
                    Toast.makeText(FavoritesActivity.this, "Removed from favorites", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(FavoritesActivity.this, "Failed to remove favorite", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                Toast.makeText(FavoritesActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupBottomNavigation() {
        ImageView ivHome = findViewById(R.id.iv_home);
        ImageView ivFavorites = findViewById(R.id.iv_favorites);
        ImageView ivMap = findViewById(R.id.iv_map);
        ImageView ivProfile = findViewById(R.id.iv_profile);

        // Set favorites as selected - icons and text are already styled in layout

        ivHome.setOnClickListener(v -> {
            Intent intent = new Intent(FavoritesActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
            overridePendingTransition(0, 0);
        });

        ivFavorites.setOnClickListener(v -> {
            // Already on favorites screen
        });

        ivMap.setOnClickListener(v -> {
            Intent intent = new Intent(FavoritesActivity.this, MapActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });

        ivProfile.setOnClickListener(v -> {
            Intent intent = new Intent(FavoritesActivity.this, ProfileActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
    }

    private void loadFavorites() {
        if (!tokenManager.isLoggedIn()) {
            llEmptyState.setVisibility(View.VISIBLE);
            tvEmptyState.setText("Please login to view favorites");
            progressBar.setVisibility(View.GONE);
            favoritesAdapter.updatePlaces(new ArrayList<>());
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        llEmptyState.setVisibility(View.GONE);
        // Token is automatically added by interceptor

        Call<ApiResponse<List<ApiPlace>>> call = apiService.getFavorites();
        call.enqueue(new Callback<ApiResponse<List<ApiPlace>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<ApiPlace>>> call, Response<ApiResponse<List<ApiPlace>>> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<ApiPlace>> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getPayload() != null) {
                        List<ApiPlace> apiPlaces = apiResponse.getPayload();
                        favoritesList = PlaceConverter.apiPlacesToPlaces(apiPlaces);
                        
                        // Mark all as favorites
                        for (Place place : favoritesList) {
                            place.setFavorite(true);
                        }
                        
                        favoritesAdapter.updatePlaces(favoritesList);

                        if (favoritesList.isEmpty()) {
                            llEmptyState.setVisibility(View.VISIBLE);
                            tvEmptyState.setText("No favorites yet\nStart exploring and add places you love!");
                        } else {
                            llEmptyState.setVisibility(View.GONE);
                        }
                    } else {
                        showError("Failed to load favorites");
                    }
                } else {
                    showError("Failed to load favorites");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<ApiPlace>>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                showError("Network error: " + t.getMessage());
            }
        });
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        llEmptyState.setVisibility(View.VISIBLE);
        tvEmptyState.setText("Error loading favorites");
        favoritesAdapter.updatePlaces(new ArrayList<>());
    }
}

