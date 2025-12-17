package com.example.tourplaceapp.ui;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.EditText;
import android.widget.RatingBar;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.tourplaceapp.R;
import com.example.tourplaceapp.api.ApiService;
import com.example.tourplaceapp.api.ApiClient;
import com.example.tourplaceapp.api.models.Review;
import com.example.tourplaceapp.api.models.PlaceRatingStats;
import com.example.tourplaceapp.api.models.CreateReviewRequest;
import com.example.tourplaceapp.data.Place;
import com.example.tourplaceapp.utils.PlaceConverter;
import com.example.tourplaceapp.utils.TokenManager;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PlaceDetailActivity extends AppCompatActivity {

    private Place place;
    private ImageView ivFavorite;
    private boolean isFavorite = false;
    private ApiService apiService;
    private TokenManager tokenManager;
    private String placeId;
    private RecyclerView rvReviews;
    private TextView tvAverageRating;
    private TextView tvTotalReviews;
    private RatingBar ratingHeaderBar;
    private RatingBar ratingSummaryBar;
    private ProgressBar pb5, pb4, pb3, pb2, pb1;
    private TextView tvPercent5, tvPercent4, tvPercent3, tvPercent2, tvPercent1;
    private View btnAddReview;
    private final List<Review> currentReviews = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_place_detail);

        apiService = ApiClient.getApiService();
        tokenManager = new TokenManager(this);

        place = (Place) getIntent().getSerializableExtra("place");
        if (place == null) {
            finish();
            return;
        }

        placeId = place.getId();
        setupViews();
        loadPlaceData();
    }

    private void setupViews() {
        findViewById(R.id.iv_back).setOnClickListener(v -> finish());
        
        ivFavorite = findViewById(R.id.iv_favorite);
        isFavorite = place.isFavorite();
        updateFavoriteIcon();
        ivFavorite.setOnClickListener(v -> toggleFavorite());
        
        // Share button
        findViewById(R.id.iv_share).setOnClickListener(v -> sharePlace());
        
        // Get Directions button (kept for quick navigation)
        findViewById(R.id.btn_get_directions).setOnClickListener(v -> openDirections());
        
        // Book a Tour FAB
        ExtendedFloatingActionButton fabBookTour = findViewById(R.id.fab_book_tour);
        fabBookTour.setOnClickListener(v -> {
            Toast.makeText(this, "Book a Tour feature coming soon", Toast.LENGTH_SHORT).show();
        });
        
        // Tab switching
        setupTabs();
    }
    
    private void setupTabs() {
        TextView tabOverview = findViewById(R.id.tab_overview);
        TextView tabReviews = findViewById(R.id.tab_reviews);
        
        View indicatorOverview = findViewById(R.id.indicator_overview);
        View indicatorReviews = findViewById(R.id.indicator_reviews);
        
        
        LinearLayout sectionOverview = findViewById(R.id.section_overview);
        LinearLayout sectionReviews = findViewById(R.id.section_reviews);
        
        
        View.OnClickListener tabClickListener = v -> {
            // Reset all tabs
            tabOverview.setTextColor(ContextCompat.getColor(this, R.color.text_body_light));
            tabReviews.setTextColor(ContextCompat.getColor(this, R.color.text_body_light));
           
            indicatorOverview.setBackgroundResource(android.R.color.transparent);
            indicatorReviews.setBackgroundResource(android.R.color.transparent);
            
            sectionOverview.setVisibility(View.GONE);
            sectionReviews.setVisibility(View.GONE);
            
            // Set selected tab
            if (v == tabOverview || v.getId() == R.id.tab_overview_container) {
                tabOverview.setTextColor(ContextCompat.getColor(this, R.color.brand_primary));
                indicatorOverview.setBackgroundResource(R.drawable.tab_indicator_bottom);
                sectionOverview.setVisibility(View.VISIBLE);
            } else if (v == tabReviews || v.getId() == R.id.tab_reviews_container) {
                tabReviews.setTextColor(ContextCompat.getColor(this, R.color.brand_primary));
                indicatorReviews.setBackgroundResource(R.drawable.tab_indicator_bottom);
                sectionReviews.setVisibility(View.VISIBLE);
            }
        };
        
        findViewById(R.id.tab_overview_container).setOnClickListener(tabClickListener);
        findViewById(R.id.tab_reviews_container).setOnClickListener(tabClickListener);
        
        // Set Overview as default
        findViewById(R.id.tab_overview_container).performClick();
    }
    
    private void sharePlace() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, place.getName());
        shareIntent.putExtra(Intent.EXTRA_TEXT, place.getName() + "\n" + place.getDescription());
        startActivity(Intent.createChooser(shareIntent, "Share place"));
    }
    
    private void openDirections() {
        if (!hasValidCoordinates(place.getLatitude(), place.getLongitude())) {
            Toast.makeText(this, "Location unavailable", Toast.LENGTH_SHORT).show();
            return;
        }
        String uri = "geo:" + place.getLatitude() + "," + place.getLongitude() + "?q=" + place.getLatitude() + "," + place.getLongitude() + "(" + place.getName() + ")";
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        intent.setPackage("com.google.android.apps.maps");
        try {
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                // Fallback to web browser
                uri = "https://www.google.com/maps/search/?api=1&query=" + place.getLatitude() + "," + place.getLongitude();
                intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                startActivity(intent);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Unable to open map", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadPlaceData() {
        // Load from passed place first
        bindPlaceUi();

        // Initialize reviews section
        setupReviewsSection();
        
        // Fetch reviews and rating stats (public endpoint, no auth needed)
        fetchReviews();
        fetchRatingStats();

        // Fetch fresh data from API if user is logged in
        if (tokenManager.isLoggedIn()) {
            fetchPlaceDetails();
        }
    }

    private void fetchPlaceDetails() {
        // Token is automatically added by interceptor if available
        Call<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.ApiPlace>> call = apiService.getPlaceById(placeId);

        call.enqueue(new Callback<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.ApiPlace>>() {
            @Override
            public void onResponse(Call<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.ApiPlace>> call, Response<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.ApiPlace>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.ApiPlace> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getPayload() != null) {
                        com.example.tourplaceapp.api.models.ApiPlace apiPlace = apiResponse.getPayload();
                        place = PlaceConverter.apiPlaceToPlace(apiPlace);
                        isFavorite = place.isFavorite();
                        updateFavoriteIcon();
                        bindPlaceUi();
                    }
                }
            }

            @Override
            public void onFailure(Call<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.ApiPlace>> call, Throwable t) {
                // Silently fail, use cached data
            }
        });
    }

    private void toggleFavorite() {
        if (!tokenManager.isLoggedIn()) {
            Toast.makeText(this, "Please login to add favorites", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!tokenManager.isLoggedIn()) return;

        if (isFavorite) {
            // Remove favorite
            // Token is automatically added by interceptor
            Call<com.example.tourplaceapp.api.models.ApiResponse<Void>> call = apiService.removeFavorite(placeId);
            call.enqueue(new Callback<com.example.tourplaceapp.api.models.ApiResponse<Void>>() {
                @Override
                public void onResponse(Call<com.example.tourplaceapp.api.models.ApiResponse<Void>> call, Response<com.example.tourplaceapp.api.models.ApiResponse<Void>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        isFavorite = false;
                        place.setFavorite(false);
                        updateFavoriteIcon();
                    } else {
                        Toast.makeText(PlaceDetailActivity.this, "Failed to remove favorite", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<com.example.tourplaceapp.api.models.ApiResponse<Void>> call, Throwable t) {
                    Toast.makeText(PlaceDetailActivity.this, "Network error", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // Add favorite
            // Token is automatically added by interceptor
            Call<com.example.tourplaceapp.api.models.ApiResponse<Object>> call = apiService.addFavorite(placeId);
            call.enqueue(new Callback<com.example.tourplaceapp.api.models.ApiResponse<Object>>() {
                @Override
                public void onResponse(Call<com.example.tourplaceapp.api.models.ApiResponse<Object>> call, Response<com.example.tourplaceapp.api.models.ApiResponse<Object>> response) {
                    if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                        isFavorite = true;
                        place.setFavorite(true);
                        updateFavoriteIcon();
                    } else {
                        Toast.makeText(PlaceDetailActivity.this, "Failed to add favorite", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<com.example.tourplaceapp.api.models.ApiResponse<Object>> call, Throwable t) {
                    Toast.makeText(PlaceDetailActivity.this, "Network error", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void updateFavoriteIcon() {
        ivFavorite.setImageResource(isFavorite ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_outline);
    }
    
    private void bindPlaceUi() {
        ImageView ivPlaceImage = findViewById(R.id.iv_place_image);
        TextView tvPlaceName = findViewById(R.id.tv_place_name);
        TextView tvDescription = findViewById(R.id.tv_description);
        RecyclerView rvAdditional = findViewById(R.id.rv_additional_images);
        TextView tvRating = findViewById(R.id.tv_rating);
        ratingHeaderBar = findViewById(R.id.rating_header_bar);
        ratingSummaryBar = findViewById(R.id.rating_summary_bar);

        List<String> additional = place.getAdditionalImages();
        String headerImage = (additional != null && !additional.isEmpty()) ? additional.get(0) : place.getImageUrl();

        Glide.with(this)
                .load(headerImage)
                .placeholder(R.drawable.ic_launcher_background)
                .into(ivPlaceImage);

        if (rvAdditional != null) {
            if (additional != null && !additional.isEmpty()) {
                rvAdditional.setVisibility(View.VISIBLE);
                if (rvAdditional.getLayoutManager() == null) {
                    rvAdditional.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
                }
                rvAdditional.setAdapter(new AdditionalImagesAdapter(this, additional));
            } else {
                rvAdditional.setVisibility(View.GONE);
            }
        }

        tvPlaceName.setText(place.getName() != null ? place.getName() : "Place");
        tvDescription.setText(place.getDescription() != null && !place.getDescription().isEmpty()
                ? place.getDescription() : "No description available.");

        // Keep default rating text; will be updated by stats
        if (tvRating != null) {
            tvRating.setText("0.0 (0 reviews)");
        }
        if (ratingHeaderBar != null) {
            ratingHeaderBar.setRating(0f);
        }
        if (ratingSummaryBar != null) {
            ratingSummaryBar.setRating(0f);
        }
    }

    private boolean hasValidCoordinates(double lat, double lng) {
        return !(Double.isNaN(lat) || Double.isNaN(lng) || (lat == 0 && lng == 0));
    }
    
    private void setupReviewsSection() {
        // Initialize RecyclerView for reviews
        rvReviews = findViewById(R.id.rv_reviews);
        if (rvReviews != null) {
            rvReviews.setLayoutManager(new LinearLayoutManager(this));
            rvReviews.setAdapter(new ReviewAdapter(new ArrayList<>()));
        }
        
        // Initialize rating views
        tvAverageRating = findViewById(R.id.tv_average_rating);
        tvTotalReviews = findViewById(R.id.tv_total_reviews);
        ratingSummaryBar = findViewById(R.id.rating_summary_bar);
        
        pb5 = findViewById(R.id.progress_rating_5);
        pb4 = findViewById(R.id.progress_rating_4);
        pb3 = findViewById(R.id.progress_rating_3);
        pb2 = findViewById(R.id.progress_rating_2);
        pb1 = findViewById(R.id.progress_rating_1);
        
        tvPercent5 = findViewById(R.id.tv_rating_percent_5);
        tvPercent4 = findViewById(R.id.tv_rating_percent_4);
        tvPercent3 = findViewById(R.id.tv_rating_percent_3);
        tvPercent2 = findViewById(R.id.tv_rating_percent_2);
        tvPercent1 = findViewById(R.id.tv_rating_percent_1);
        
        btnAddReview = findViewById(R.id.btn_add_review);
        if (btnAddReview != null) {
            btnAddReview.setOnClickListener(v -> showAddReviewDialog());
        }
    }
    
    private void fetchReviews() {
        Call<com.example.tourplaceapp.api.models.ApiResponse<List<Review>>> call = apiService.getReviewsByPlace(placeId);
        
        call.enqueue(new Callback<com.example.tourplaceapp.api.models.ApiResponse<List<Review>>>() {
            @Override
            public void onResponse(Call<com.example.tourplaceapp.api.models.ApiResponse<List<Review>>> call, 
                                   Response<com.example.tourplaceapp.api.models.ApiResponse<List<Review>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.example.tourplaceapp.api.models.ApiResponse<List<Review>> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getPayload() != null) {
                        List<Review> reviews = apiResponse.getPayload();
                        currentReviews.clear();
                        currentReviews.addAll(reviews);
                        updateReviewsList(reviews);
                        // If rating stats haven't arrived or are missing, derive average from reviews
                        applyLocalAverageFromReviews();
                    }
                }
            }
            
            @Override
            public void onFailure(Call<com.example.tourplaceapp.api.models.ApiResponse<List<Review>>> call, Throwable t) {
                // Silently fail - reviews are optional
            }
        });
    }
    
    private void fetchRatingStats() {
        Call<com.example.tourplaceapp.api.models.ApiResponse<PlaceRatingStats>> call = apiService.getPlaceRatingStats(placeId);
        
        call.enqueue(new Callback<com.example.tourplaceapp.api.models.ApiResponse<PlaceRatingStats>>() {
            @Override
            public void onResponse(Call<com.example.tourplaceapp.api.models.ApiResponse<PlaceRatingStats>> call, 
                                   Response<com.example.tourplaceapp.api.models.ApiResponse<PlaceRatingStats>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    com.example.tourplaceapp.api.models.ApiResponse<PlaceRatingStats> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getPayload() != null) {
                        PlaceRatingStats stats = apiResponse.getPayload();
                        updateRatingStats(stats);
                    }
                }
            }
            
            @Override
            public void onFailure(Call<com.example.tourplaceapp.api.models.ApiResponse<PlaceRatingStats>> call, Throwable t) {
                // Silently fail - rating stats are optional
            }
        });
    }
    
    private void updateReviewsList(List<Review> reviews) {
        if (rvReviews != null && rvReviews.getAdapter() != null) {
            ReviewAdapter adapter = (ReviewAdapter) rvReviews.getAdapter();
            adapter.updateReviews(reviews);
        }
    }
    
    private void updateRatingStats(PlaceRatingStats stats) {
        // Update average rating and total reviews
        Double avgDouble = stats.getAverageRating();
        long total = stats.getTotalReviews() != null ? stats.getTotalReviews() : 0L;

        if (tvAverageRating != null) {
            tvAverageRating.setText(String.format("%.1f", avgDouble != null ? avgDouble : 0.0));
        }
        if (tvTotalReviews != null) {
            tvTotalReviews.setText("(" + total + " reviews)");
        }

        // Update rating bars
        float avg = avgDouble != null ? avgDouble.floatValue() : 0f;
        if (ratingSummaryBar != null) {
            ratingSummaryBar.setVisibility(View.VISIBLE);
            ratingSummaryBar.setRating(avg);
            ratingSummaryBar.invalidate();
        }
        if (ratingHeaderBar != null) {
            ratingHeaderBar.setVisibility(View.VISIBLE);
            ratingHeaderBar.setRating(avg);
            ratingHeaderBar.invalidate();
        }

        // Update main rating display
        TextView tvRating = findViewById(R.id.tv_rating);
        if (tvRating != null) {
            tvRating.setText(String.format("%.1f (%d reviews)", avg, total));
        }
        
        // Update rating breakdown progress bars
        if (total > 0) {
            updateRatingProgressBar(5, stats.getRatingCount5(), total, pb5, tvPercent5);
            updateRatingProgressBar(4, stats.getRatingCount4(), total, pb4, tvPercent4);
            updateRatingProgressBar(3, stats.getRatingCount3(), total, pb3, tvPercent3);
            updateRatingProgressBar(2, stats.getRatingCount2(), total, pb2, tvPercent2);
            updateRatingProgressBar(1, stats.getRatingCount1(), total, pb1, tvPercent1);
        } else {
            resetRatingProgressBar(pb5, tvPercent5);
            resetRatingProgressBar(pb4, tvPercent4);
            resetRatingProgressBar(pb3, tvPercent3);
            resetRatingProgressBar(pb2, tvPercent2);
            resetRatingProgressBar(pb1, tvPercent1);
        }

        // Also update star text already done above
    }
    
    private void updateRatingProgressBar(int rating, Long count, Long total, ProgressBar progressBar, TextView percentText) {
        if (count == null || total == null || total == 0 || progressBar == null || percentText == null) return;
        
        int percentage = (int) ((count * 100.0) / total);
        progressBar.setProgress(percentage);
        percentText.setText(percentage + "%");
    }

    private void resetRatingProgressBar(ProgressBar progressBar, TextView percentText) {
        if (progressBar != null) progressBar.setProgress(0);
        if (percentText != null) percentText.setText("0%");
    }

    private void applyLocalAverageFromReviews() {
        if (currentReviews.isEmpty()) {
            return;
        }
        double sum = 0;
        int count = 0;
        for (Review r : currentReviews) {
            if (r.getRating() != null) {
                sum += r.getRating();
                count++;
            }
        }
        if (count == 0) return;
        double avg = sum / count;

        if (tvAverageRating != null) {
            tvAverageRating.setText(String.format("%.1f", avg));
        }
        if (tvTotalReviews != null) {
            tvTotalReviews.setText("(" + count + " reviews)");
        }
        if (ratingSummaryBar != null) {
            ratingSummaryBar.setVisibility(View.VISIBLE);
            ratingSummaryBar.setRating((float) avg);
            ratingSummaryBar.invalidate();
        }
        if (ratingHeaderBar != null) {
            ratingHeaderBar.setVisibility(View.VISIBLE);
            ratingHeaderBar.setRating((float) avg);
            ratingHeaderBar.invalidate();
        }
        TextView tvRating = findViewById(R.id.tv_rating);
        if (tvRating != null) {
            tvRating.setText(String.format("%.1f (%d reviews)", avg, count));
        }
    }

    private void showAddReviewDialog() {
        if (!tokenManager.isLoggedIn()) {
            Toast.makeText(this, "Please login to add a review", Toast.LENGTH_SHORT).show();
            return;
        }

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        container.setPadding(padding, padding, padding, padding);

        RatingBar ratingBar = new RatingBar(this, null, android.R.attr.ratingBarStyleSmall);
        ratingBar.setNumStars(5);
        ratingBar.setMax(5);
        ratingBar.setStepSize(1f);
        ratingBar.setRating(0f);
        ratingBar.setIsIndicator(false);
        ratingBar.setScaleX(1.0f);
        ratingBar.setScaleY(1.0f);
        ratingBar.setSplitTrack(false);
        ratingBar.setProgress(0);
        ratingBar.setSecondaryProgress(0);
        int filledStar = ContextCompat.getColor(this, R.color.star_yellow);
        int emptyStar = ContextCompat.getColor(this, R.color.star_gray);
        ColorStateList filledTint = ColorStateList.valueOf(filledStar);
        ColorStateList emptyTint = ColorStateList.valueOf(emptyStar);
        ratingBar.setProgressTintList(filledTint);
        ratingBar.setSecondaryProgressTintList(emptyTint);
        ratingBar.setProgressBackgroundTintList(emptyTint);
        ratingBar.setPadding(0, 0, 0, 0);
        LinearLayout.LayoutParams rbParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        rbParams.bottomMargin = (int) (8 * getResources().getDisplayMetrics().density);
        ratingBar.setLayoutParams(rbParams);

        EditText etComment = new EditText(this);
        etComment.setHint("Write your review (optional)");
        etComment.setMinLines(2);
        etComment.setMaxLines(4);

        container.addView(ratingBar);
        container.addView(etComment);

        new AlertDialog.Builder(this)
                .setTitle("Add Review")
                .setView(container)
                .setPositiveButton("Submit", (dialog, which) -> {
                    int rating = (int) ratingBar.getRating();
                    if (rating < 1) rating = 1;
                    String comment = etComment.getText().toString().trim();

                    CreateReviewRequest request = new CreateReviewRequest(placeId, rating, comment);
                    Call<com.example.tourplaceapp.api.models.ApiResponse<Review>> call = apiService.createReview(request);
                    call.enqueue(new Callback<com.example.tourplaceapp.api.models.ApiResponse<Review>>() {
                        @Override
                        public void onResponse(Call<com.example.tourplaceapp.api.models.ApiResponse<Review>> call, Response<com.example.tourplaceapp.api.models.ApiResponse<Review>> response) {
                            if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                                Toast.makeText(PlaceDetailActivity.this, "Review submitted", Toast.LENGTH_SHORT).show();
                                fetchReviews();
                                fetchRatingStats();
                            } else {
                                Toast.makeText(PlaceDetailActivity.this, "Failed to submit review", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<com.example.tourplaceapp.api.models.ApiResponse<Review>> call, Throwable t) {
                            Toast.makeText(PlaceDetailActivity.this, "Network error", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    // Simple ReviewAdapter class
    private static class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {
        private List<Review> reviews;
        
        public ReviewAdapter(List<Review> reviews) {
            this.reviews = reviews != null ? reviews : new ArrayList<>();
        }
        
        public void updateReviews(List<Review> newReviews) {
            this.reviews = newReviews != null ? newReviews : new ArrayList<>();
            notifyDataSetChanged();
        }
        
        @Override
        public ReviewViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            // Create a simple TextView for each review (you can create a proper layout later)
            TextView textView = new TextView(parent.getContext());
            textView.setPadding(16, 16, 16, 16);
            textView.setTextSize(14);
            return new ReviewViewHolder(textView);
        }
        
        @Override
        public void onBindViewHolder(ReviewViewHolder holder, int position) {
            Review review = reviews.get(position);
            if (holder.itemView instanceof TextView) {
                TextView tv = (TextView) holder.itemView;
                String reviewText = review.getUserName() + " - " + 
                                  (review.getRating() != null ? review.getRating() + " stars\n" : "") +
                                  (review.getComment() != null ? review.getComment() : "No comment");
                tv.setText(reviewText);
            }
        }
        
        @Override
        public int getItemCount() {
            return reviews.size();
        }
        
        static class ReviewViewHolder extends RecyclerView.ViewHolder {
            public ReviewViewHolder(android.view.View itemView) {
                super(itemView);
            }
        }
    }

    private static class AdditionalImagesAdapter extends RecyclerView.Adapter<AdditionalImagesAdapter.ImageViewHolder> {
        private final List<String> images;
        private final android.content.Context context;

        AdditionalImagesAdapter(android.content.Context context, List<String> images) {
            this.context = context;
            this.images = images != null ? images : new ArrayList<>();
        }

        @Override
        public ImageViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            ImageView iv = new ImageView(context);
            RecyclerView.LayoutParams lp = new RecyclerView.LayoutParams(
                    dpToPx(context, 220),
                    RecyclerView.LayoutParams.MATCH_PARENT
            );
            lp.setMarginEnd(dpToPx(context, 12));
            iv.setLayoutParams(lp);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setAdjustViewBounds(true);
            return new ImageViewHolder(iv);
        }

        @Override
        public void onBindViewHolder(ImageViewHolder holder, int position) {
            String url = images.get(position);
            Glide.with(context)
                    .load(url)
                    .placeholder(R.drawable.ic_launcher_background)
                    .into(holder.imageView);
        }

        @Override
        public int getItemCount() {
            return images.size();
        }

        static class ImageViewHolder extends RecyclerView.ViewHolder {
            ImageView imageView;
            ImageViewHolder(View itemView) {
                super(itemView);
                imageView = (ImageView) itemView;
            }
        }

        private static int dpToPx(android.content.Context context, int dp) {
            return (int) (dp * context.getResources().getDisplayMetrics().density);
        }
    }
}

