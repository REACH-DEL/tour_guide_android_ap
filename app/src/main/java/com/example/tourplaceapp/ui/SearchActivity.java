package com.example.tourplaceapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tourplaceapp.R;
import com.example.tourplaceapp.adapters.SearchHistoryAdapter;
import com.example.tourplaceapp.adapters.SearchResultsAdapter;
import com.example.tourplaceapp.api.ApiClient;
import com.example.tourplaceapp.api.ApiService;
import com.example.tourplaceapp.api.models.ApiPlace;
import com.example.tourplaceapp.api.models.ApiResponse;
import com.example.tourplaceapp.api.models.CreateSearchHistoryRequest;
import com.example.tourplaceapp.api.models.SearchHistory;
import com.example.tourplaceapp.api.models.SearchResult;
import com.example.tourplaceapp.data.Place;
import com.example.tourplaceapp.utils.PlaceConverter;
import com.example.tourplaceapp.utils.TokenManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchActivity extends AppCompatActivity {

    private EditText etSearch;
    private ImageView ivBack;
    private RecyclerView rvSearchResults;
    private ProgressBar progressBar;
    private TextView tvNoResults;
    private SearchResultsAdapter searchAdapter;
    private SearchHistoryAdapter searchHistoryAdapter;
    private ApiService apiService;
    private TokenManager tokenManager;
    private Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;
    private static final long SEARCH_DELAY = 500; // 500ms delay for debouncing
    private boolean isShowingHistory = false;
    private java.util.Set<String> placeIdsInHistory = new java.util.HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        // Initialize ApiClient
        ApiClient.initialize(this);
        apiService = ApiClient.getApiService();
        tokenManager = new TokenManager(this);

        etSearch = findViewById(R.id.et_search);
        ivBack = findViewById(R.id.iv_back);
        rvSearchResults = findViewById(R.id.rv_search_results);
        progressBar = findViewById(R.id.progress_bar);
        tvNoResults = findViewById(R.id.tv_no_results);

        setupRecyclerView();
        setupSearchListener();
        setupBackButton();

        // Load search history if user is logged in
        if (tokenManager.isLoggedIn()) {
            loadSearchHistory();
        }

        // Focus on search field and show keyboard
        etSearch.requestFocus();
    }

    private void setupRecyclerView() {
        searchAdapter = new SearchResultsAdapter(new ArrayList<>(), place -> {
            // Save search history and fetch full place details
            saveSearchHistory(place.getId());
            fetchPlaceDetails(place.getId());
        }, place -> {
            // Delete search history for this place
            deleteSearchHistoryByPlaceId(place.getId());
        });
        
        searchHistoryAdapter = new SearchHistoryAdapter(new ArrayList<>(), new SearchHistoryAdapter.OnSearchHistoryClickListener() {
            @Override
            public void onSearchHistoryClick(SearchHistory searchHistory) {
                // Update search history timestamp and navigate to place
                updateSearchHistoryTimestamp(searchHistory.getSearchId());
                fetchPlaceDetails(searchHistory.getPlaceId());
            }

            @Override
            public void onDeleteClick(SearchHistory searchHistory) {
                deleteSearchHistory(searchHistory.getSearchId());
            }
        });
        
        rvSearchResults.setLayoutManager(new LinearLayoutManager(this));
        rvSearchResults.setAdapter(searchHistoryAdapter); // Start with history adapter
        isShowingHistory = true;
    }

    private void fetchPlaceDetails(String placeId) {
        progressBar.setVisibility(View.VISIBLE);
        // Token is automatically added by interceptor if available
        
        Call<ApiResponse<ApiPlace>> call = apiService.getPlaceById(placeId);
        
        call.enqueue(new Callback<ApiResponse<ApiPlace>>() {
            @Override
            public void onResponse(Call<ApiResponse<ApiPlace>> call, Response<ApiResponse<ApiPlace>> response) {
                progressBar.setVisibility(View.GONE);
                
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<ApiPlace> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getPayload() != null) {
                        ApiPlace apiPlace = apiResponse.getPayload();
                        Place place = PlaceConverter.apiPlaceToPlace(apiPlace);
                        
                        Intent intent = new Intent(SearchActivity.this, PlaceDetailActivity.class);
                        intent.putExtra("place", place);
                        startActivity(intent);
                    } else {
                        Toast.makeText(SearchActivity.this, "Failed to load place details", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(SearchActivity.this, "Failed to load place details", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<ApiPlace>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(SearchActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void loadSearchHistory() {
        String token = tokenManager.getToken();
        if (token == null || token.isEmpty()) {
            return;
        }
        
        Call<ApiResponse<List<SearchHistory>>> call = apiService.getSearchHistory();
        call.enqueue(new Callback<ApiResponse<List<SearchHistory>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<SearchHistory>>> call, Response<ApiResponse<List<SearchHistory>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<SearchHistory>> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getPayload() != null) {
                        List<SearchHistory> historyList = apiResponse.getPayload();
                        
                        // Update set of place IDs in history
                        placeIdsInHistory.clear();
                        for (SearchHistory history : historyList) {
                            if (history.getPlaceId() != null) {
                                placeIdsInHistory.add(history.getPlaceId());
                            }
                        }
                        
                        // Update adapter with place IDs in history
                        searchAdapter.setPlaceIdsInHistory(placeIdsInHistory);
                        
                        if (!historyList.isEmpty() && isShowingHistory) {
                            searchHistoryAdapter.updateSearchHistory(historyList);
                            tvNoResults.setVisibility(View.GONE);
                        }
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<SearchHistory>>> call, Throwable t) {
                // Silently fail - search history is optional
            }
        });
    }
    
    private void saveSearchHistory(String placeId) {
        String token = tokenManager.getToken();
        if (token == null || token.isEmpty()) {
            return;
        }
        
        CreateSearchHistoryRequest request = new CreateSearchHistoryRequest(placeId);
        Call<ApiResponse<SearchHistory>> call = apiService.createSearchHistory(request);
        call.enqueue(new Callback<ApiResponse<SearchHistory>>() {
            @Override
            public void onResponse(Call<ApiResponse<SearchHistory>> call, Response<ApiResponse<SearchHistory>> response) {
                // Reload search history after saving
                if (response.isSuccessful()) {
                    loadSearchHistory();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<SearchHistory>> call, Throwable t) {
                // Silently fail - search history is optional
            }
        });
    }
    
    private void updateSearchHistoryTimestamp(String searchId) {
        String token = tokenManager.getToken();
        if (token == null || token.isEmpty()) {
            return;
        }
        
        Call<ApiResponse<Void>> call = apiService.updateSearchHistory(searchId);
        call.enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                // Reload search history after updating
                if (response.isSuccessful()) {
                    loadSearchHistory();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                // Silently fail
            }
        });
    }
    
    private void deleteSearchHistory(String searchId) {
        String token = tokenManager.getToken();
        if (token == null || token.isEmpty()) {
            return;
        }
        
        Call<ApiResponse<Void>> call = apiService.deleteSearchHistory(searchId);
        call.enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful()) {
                    // Reload search history after deleting
                    loadSearchHistory();
                    Toast.makeText(SearchActivity.this, "Search history deleted", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(SearchActivity.this, "Failed to delete", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                Toast.makeText(SearchActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deleteSearchHistoryByPlaceId(String placeId) {
        String token = tokenManager.getToken();
        if (token == null || token.isEmpty()) {
            Toast.makeText(SearchActivity.this, "Please login to delete search history", Toast.LENGTH_SHORT).show();
            return;
        }

        // First, load search history to find the entry with this placeId
        Call<ApiResponse<List<SearchHistory>>> call = apiService.getSearchHistory();
        call.enqueue(new Callback<ApiResponse<List<SearchHistory>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<SearchHistory>>> call, Response<ApiResponse<List<SearchHistory>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<SearchHistory>> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getPayload() != null) {
                        List<SearchHistory> historyList = apiResponse.getPayload();
                        // Find the search history entry with matching placeId
                        for (SearchHistory history : historyList) {
                            if (history.getPlaceId() != null && history.getPlaceId().equals(placeId)) {
                                // Found it, delete it
                                deleteSearchHistory(history.getSearchId());
                                return;
                            }
                        }
                        Toast.makeText(SearchActivity.this, "No search history found for this place", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<SearchHistory>>> call, Throwable t) {
                Toast.makeText(SearchActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupSearchListener() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Cancel previous search request
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }

                String query = s.toString().trim();
                if (query.isEmpty()) {
                    // Show search history when field is empty
                    if (tokenManager.isLoggedIn()) {
                        showSearchHistory();
                    } else {
                        searchAdapter.updatePlaces(new ArrayList<>());
                        tvNoResults.setVisibility(View.GONE);
                    }
                    progressBar.setVisibility(View.GONE);
                    return;
                }

                // Switch to search results adapter
                if (isShowingHistory) {
                    rvSearchResults.setAdapter(searchAdapter);
                    isShowingHistory = false;
                }

                // Show progress bar
                progressBar.setVisibility(View.VISIBLE);
                tvNoResults.setVisibility(View.GONE);

                // Debounce search - wait 500ms after user stops typing
                searchRunnable = () -> performSearch(query);
                searchHandler.postDelayed(searchRunnable, SEARCH_DELAY);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void performSearch(String query) {
        if (query.isEmpty()) {
            return;
        }

        Call<ApiResponse<List<SearchResult>>> call = apiService.searchPlaces(query);
        call.enqueue(new Callback<ApiResponse<List<SearchResult>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<SearchResult>>> call, Response<ApiResponse<List<SearchResult>>> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<SearchResult>> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getPayload() != null) {
                        List<SearchResult> searchResults = apiResponse.getPayload();
                        List<Place> places = new ArrayList<>();
                        
                        // Convert SearchResult to Place
                        for (SearchResult result : searchResults) {
                            Place place = PlaceConverter.fromSearchResult(result);
                            if (place != null) {
                                places.add(place);
                            }
                        }

                        // Sort places: those in history first, then others
                        java.util.Collections.sort(places, (p1, p2) -> {
                            boolean p1InHistory = placeIdsInHistory.contains(p1.getId());
                            boolean p2InHistory = placeIdsInHistory.contains(p2.getId());
                            
                            if (p1InHistory && !p2InHistory) {
                                return -1; // p1 comes first
                            } else if (!p1InHistory && p2InHistory) {
                                return 1; // p2 comes first
                            } else {
                                return 0; // maintain original order
                            }
                        });

                        searchAdapter.updatePlaces(places);
                        // Update adapter with current place IDs in history
                        searchAdapter.setPlaceIdsInHistory(placeIdsInHistory);
                        
                        if (places.isEmpty()) {
                            tvNoResults.setVisibility(View.VISIBLE);
                            tvNoResults.setText("No results found for \"" + query + "\"");
                        } else {
                            tvNoResults.setVisibility(View.GONE);
                        }
                    } else {
                        showError("Search failed: " + (apiResponse.getMessage() != null ? apiResponse.getMessage() : "Unknown error"));
                    }
                } else {
                    showError("Search failed. Please try again.");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<SearchResult>>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                showError("Network error: " + t.getMessage());
            }
        });
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        searchAdapter.updatePlaces(new ArrayList<>());
        tvNoResults.setVisibility(View.VISIBLE);
        tvNoResults.setText("Error loading results");
    }
    
    private void showSearchHistory() {
        if (!isShowingHistory) {
            rvSearchResults.setAdapter(searchHistoryAdapter);
            isShowingHistory = true;
        }
        loadSearchHistory();
    }

    private void setupBackButton() {
        ivBack.setOnClickListener(v -> onBackPressed());
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_down, R.anim.slide_up);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (searchRunnable != null) {
            searchHandler.removeCallbacks(searchRunnable);
        }
    }
}

