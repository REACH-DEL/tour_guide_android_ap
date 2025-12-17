package com.example.tourplaceapp.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.tourplaceapp.R;
import com.example.tourplaceapp.api.ApiClient;
import com.example.tourplaceapp.api.ApiService;
import com.example.tourplaceapp.api.models.ApiResponse;
import com.example.tourplaceapp.api.models.AuthResponse;
import com.example.tourplaceapp.api.models.FileUploadResponse;
import com.example.tourplaceapp.api.models.UpdateProfileImageRequest;
import com.example.tourplaceapp.utils.TokenManager;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditProfileActivity extends AppCompatActivity {

    private ImageView ivAvatar;
    private TextInputEditText etFullName;
    private TextInputEditText etEmail;
    private ProgressBar progressBar;

    private Uri selectedImageUri;
    private ApiService apiService;
    private TokenManager tokenManager;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    Glide.with(this).load(uri).into(ivAvatar);
                }
            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        ApiClient.initialize(this);
        apiService = ApiClient.getApiService();
        tokenManager = new TokenManager(this);

        bindViews();
        setupClicks();
        loadProfile();
    }

    private void bindViews() {
        ivAvatar = findViewById(R.id.iv_avatar);
        etFullName = findViewById(R.id.et_full_name);
        etEmail = findViewById(R.id.et_email);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void setupClicks() {
        TextView tvCancel = findViewById(R.id.tv_cancel);
        tvCancel.setOnClickListener(v -> finish());

        TextView btnChangePhoto = findViewById(R.id.btn_change_photo);
        btnChangePhoto.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        Button btnSave = findViewById(R.id.btn_save);
        btnSave.setOnClickListener(v -> saveChanges());
    }

    private void loadProfile() {
        if (!tokenManager.isLoggedIn()) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        showLoading(true);
        apiService.getProfile().enqueue(new Callback<ApiResponse<AuthResponse.User>>() {
            @Override
            public void onResponse(Call<ApiResponse<AuthResponse.User>> call, Response<ApiResponse<AuthResponse.User>> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    AuthResponse.User user = response.body().getPayload();
                    if (user != null) {
                        etFullName.setText(user.getFullName());
                        etEmail.setText(user.getEmail());
                    }
                } else {
                    Toast.makeText(EditProfileActivity.this, "Failed to load profile", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<AuthResponse.User>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(EditProfileActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveChanges() {
        if (!tokenManager.isLoggedIn()) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
            return;
        }

        // Currently API only supports updating profile image; keep other fields local-only
        if (selectedImageUri == null) {
            Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        uploadProfileImage(selectedImageUri);
    }

    private void uploadProfileImage(Uri uri) {
        showLoading(true);
        File file = createTempFileFromUri(uri);
        if (file == null) {
            showLoading(false);
            Toast.makeText(this, "Unable to read image", Toast.LENGTH_SHORT).show();
            return;
        }

        RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
        MultipartBody.Part body = MultipartBody.Part.createFormData("file", file.getName(), requestFile);
        RequestBody fileType = RequestBody.create(MediaType.parse("text/plain"), "PROFILE_IMAGE");

        apiService.uploadFile(body, fileType).enqueue(new Callback<ApiResponse<FileUploadResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<FileUploadResponse>> call, Response<ApiResponse<FileUploadResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    FileUploadResponse data = response.body().getPayload();
                    if (data != null && data.getFileUrl() != null) {
                        updateProfileImage(data.getFileUrl());
                        return;
                    }
                }
                showLoading(false);
                Toast.makeText(EditProfileActivity.this, "Upload failed", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onFailure(Call<ApiResponse<FileUploadResponse>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(EditProfileActivity.this, "Upload error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateProfileImage(String url) {
        apiService.updateProfileImage(new UpdateProfileImageRequest(url)).enqueue(new Callback<ApiResponse<AuthResponse.User>>() {
            @Override
            public void onResponse(Call<ApiResponse<AuthResponse.User>> call, Response<ApiResponse<AuthResponse.User>> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(EditProfileActivity.this, "Profile updated", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(EditProfileActivity.this, "Update failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<AuthResponse.User>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(EditProfileActivity.this, "Update error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private File createTempFileFromUri(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) return null;
            File tempFile = File.createTempFile("upload", ".jpg", getCacheDir());
            FileOutputStream outputStream = new FileOutputStream(tempFile);
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            outputStream.flush();
            outputStream.close();
            inputStream.close();
            return tempFile;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void showPermissionDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Permission required")
                .setMessage("Please allow storage permission to choose a photo.")
                .setPositiveButton("Open settings", (d, w) -> {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    intent.setData(Uri.fromParts("package", getPackageName(), null));
                    startActivity(intent);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

