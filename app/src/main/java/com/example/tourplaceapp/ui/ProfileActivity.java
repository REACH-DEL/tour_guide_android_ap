package com.example.tourplaceapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tourplaceapp.R;
import com.example.tourplaceapp.api.ApiClient;
import com.example.tourplaceapp.api.ApiService;
import com.example.tourplaceapp.api.models.ApiResponse;
import com.example.tourplaceapp.api.models.AuthResponse;
import com.example.tourplaceapp.utils.TokenManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvUserName;
    private TextView tvUserEmail;
    private Button btnLogout;
    private ProgressBar progressBar;
    private ApiService apiService;
    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize ApiClient
        ApiClient.initialize(this);
        apiService = ApiClient.getApiService();
        tokenManager = new TokenManager(this);

        initViews();
        setupClickListeners();
        setupLogoutButton();
        setupBottomNavigation();
        loadUserProfile();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Ensure profile tab is selected when on this activity
        setupBottomNavigation();
    }

    private void initViews() {
        tvUserName = findViewById(R.id.tv_user_name);
        tvUserEmail = findViewById(R.id.tv_user_email);
        btnLogout = findViewById(R.id.btn_logout);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void setupClickListeners() {
        // Back button
        ImageView ivBack = findViewById(R.id.iv_back);
        ivBack.setOnClickListener(v -> finish());

        // Done button
        TextView tvDone = findViewById(R.id.tv_done);
        tvDone.setOnClickListener(v -> finish());

        // Edit Profile
        LinearLayout llEditProfile = findViewById(R.id.ll_edit_profile);
        llEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditProfileActivity.class);
            startActivity(intent);
        });

        // Change Password
        LinearLayout llChangePassword = findViewById(R.id.ll_change_password);
        llChangePassword.setOnClickListener(v -> {
            Intent intent = new Intent(this, ChangePasswordActivity.class);
            startActivity(intent);
        });

        // Help & Support
        LinearLayout llHelpSupport = findViewById(R.id.ll_help_support);
        llHelpSupport.setOnClickListener(v -> {
            // TODO: Navigate to Help & Support screen
            Toast.makeText(this, "Help & Support - Coming soon", Toast.LENGTH_SHORT).show();
        });

        // Terms of Service
        LinearLayout llTerms = findViewById(R.id.ll_terms);
        llTerms.setOnClickListener(v -> {
            // TODO: Navigate to Terms of Service screen
            Toast.makeText(this, "Terms of Service - Coming soon", Toast.LENGTH_SHORT).show();
        });

        // Privacy Policy
        LinearLayout llPrivacy = findViewById(R.id.ll_privacy);
        llPrivacy.setOnClickListener(v -> {
            // TODO: Navigate to Privacy Policy screen
            Toast.makeText(this, "Privacy Policy - Coming soon", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadUserProfile() {
        if (!tokenManager.isLoggedIn()) {
            // User not logged in, redirect to login
            redirectToLogin();
            return;
        }

        // Try to load from saved user info first
        String userName = tokenManager.getUserName();
        String userEmail = tokenManager.getUserEmail();
        
        if (userName != null && userEmail != null) {
            tvUserName.setText(userName);
            tvUserEmail.setText(userEmail);
        }

        // Fetch fresh data from API
        progressBar.setVisibility(View.VISIBLE);
        // Token is automatically added by interceptor
        
        apiService.getProfile().enqueue(new Callback<ApiResponse<AuthResponse.User>>() {
            @Override
            public void onResponse(Call<ApiResponse<AuthResponse.User>> call, Response<ApiResponse<AuthResponse.User>> response) {
                progressBar.setVisibility(View.GONE);
                
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<AuthResponse.User> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getPayload() != null) {
                        AuthResponse.User user = apiResponse.getPayload();
                        displayUserInfo(user);
                    } else {
                        showError("Failed to load profile");
                    }
                } else {
                    showError("Failed to load profile");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<AuthResponse.User>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                showError("Network error: " + t.getMessage());
            }
        });
    }

    private void displayUserInfo(AuthResponse.User user) {
        if (user.getFullName() != null) {
            tvUserName.setText(user.getFullName());
        }
        if (user.getEmail() != null) {
            tvUserEmail.setText(user.getEmail());
        }
    }

    private void setupLogoutButton() {
        btnLogout.setOnClickListener(v -> performLogout());
    }

    private void performLogout() {
        if (!tokenManager.isLoggedIn()) {
            redirectToLogin();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        // Token is automatically added by interceptor

        apiService.logout().enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                progressBar.setVisibility(View.GONE);
                
                // Always remove token locally, even if server request fails
                // (user might have lost connection, but we still want to logout locally)
                tokenManager.logout();
                ApiClient.reset();
                
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<Void> apiResponse = response.body();
                    if (apiResponse.isSuccess()) {
                        Toast.makeText(ProfileActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                    }
                }
                
                // Redirect to login screen
                redirectToLogin();
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                
                // Even on network error, remove token locally
                tokenManager.logout();
                ApiClient.reset();
                
                Toast.makeText(ProfileActivity.this, "Logged out (offline)", Toast.LENGTH_SHORT).show();
                redirectToLogin();
            }
        });
    }

    private void redirectToLogin() {
        Intent intent = new Intent(ProfileActivity.this, SplashActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void setupBottomNavigation() {
        ImageView ivHome = findViewById(R.id.iv_home);
        ImageView ivFavorites = findViewById(R.id.iv_favorites);
        ImageView ivMap = findViewById(R.id.iv_map);
        ImageView ivProfile = findViewById(R.id.iv_profile);

        // Set profile as selected - icons and text are already styled in layout

        ivHome.setOnClickListener(v -> {
            // Navigate to HomeActivity and finish this activity
            Intent intent = new Intent(ProfileActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
            overridePendingTransition(0, 0); // No animation for smoother transition
        });

        ivFavorites.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, FavoritesActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });

        ivMap.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, MapActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });

        ivProfile.setOnClickListener(v -> {
            // Already on profile screen
        });
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}

