package com.example.tourplaceapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tourplaceapp.R;
import com.example.tourplaceapp.api.ApiService;
import com.example.tourplaceapp.api.ApiClient;
import com.example.tourplaceapp.api.models.OtpRequest;
import com.example.tourplaceapp.utils.TokenManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OtpVerificationActivity extends AppCompatActivity {

    private EditText etOtp;
    private Button btnVerify;
    private TextView tvResendOtp;
    private String email;
    private String fullName;
    private String password;
    private TokenManager tokenManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_verification);

        email = getIntent().getStringExtra("email");
        fullName = getIntent().getStringExtra("fullName");
        password = getIntent().getStringExtra("password");

        if (email == null || fullName == null || password == null) {
            Toast.makeText(this, "Missing registration data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize ApiClient with context for token interceptor
        ApiClient.initialize(this);
        
        tokenManager = new TokenManager(this);
        apiService = ApiClient.getApiService();

        findViewById(R.id.iv_back).setOnClickListener(v -> finish());

        etOtp = findViewById(R.id.et_otp);
        btnVerify = findViewById(R.id.btn_verify);
        tvResendOtp = findViewById(R.id.tv_resend_otp);

        TextView tvEmail = findViewById(R.id.tv_email);
        tvEmail.setText("OTP sent to: " + email);

        btnVerify.setOnClickListener(v -> verifyOtp());

        tvResendOtp.setOnClickListener(v -> resendOtp());
    }

    private void verifyOtp() {
        String otp = etOtp.getText().toString().trim();

        if (otp.isEmpty()) {
            etOtp.setError("OTP is required");
            return;
        }

        btnVerify.setEnabled(false);
        btnVerify.setText("Verifying...");

        OtpRequest request = new OtpRequest(email, otp);
        Call<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.AuthResponse>> call = apiService.verifyOtp(request);

        call.enqueue(new Callback<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.AuthResponse>>() {
            @Override
            public void onResponse(Call<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.AuthResponse>> call, Response<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.AuthResponse>> response) {
                btnVerify.setEnabled(true);
                btnVerify.setText("Verify");

                if (response.isSuccessful() && response.body() != null) {
                    com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.AuthResponse> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getPayload() != null) {
                        com.example.tourplaceapp.api.models.AuthResponse authResponse = apiResponse.getPayload();
                        
                        // Save token and user info
                        tokenManager.saveToken("Bearer " + authResponse.getAccessToken());
                        if (authResponse.getUser() != null) {
                            tokenManager.saveUserInfo(
                                authResponse.getUser().getUserId(),
                                authResponse.getUser().getFullName(),
                                authResponse.getUser().getEmail()
                            );
                        }

                        // Reset ApiClient to use new token
                        ApiClient.reset();
                        apiService = ApiClient.getApiService();

                        Toast.makeText(OtpVerificationActivity.this, "Registration successful", Toast.LENGTH_SHORT).show();
                        
                        Intent intent = new Intent(OtpVerificationActivity.this, HomeActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(OtpVerificationActivity.this, apiResponse.getMessage() != null ? apiResponse.getMessage() : "Verification failed", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMsg = "Verification failed";
                    if (response.errorBody() != null) {
                        try {
                            errorMsg = response.errorBody().string();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    Toast.makeText(OtpVerificationActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.AuthResponse>> call, Throwable t) {
                btnVerify.setEnabled(true);
                btnVerify.setText("Verify");
                Toast.makeText(OtpVerificationActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void resendOtp() {
        tvResendOtp.setEnabled(false);
        tvResendOtp.setText("Resending...");

        com.example.tourplaceapp.api.models.RegisterRequest request = new com.example.tourplaceapp.api.models.RegisterRequest(fullName, email, password);
        Call<com.example.tourplaceapp.api.models.ApiResponse<Void>> call = apiService.resendOtp(request);

        call.enqueue(new Callback<com.example.tourplaceapp.api.models.ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<com.example.tourplaceapp.api.models.ApiResponse<Void>> call, Response<com.example.tourplaceapp.api.models.ApiResponse<Void>> response) {
                tvResendOtp.setEnabled(true);
                tvResendOtp.setText("Resend OTP");

                if (response.isSuccessful() && response.body() != null) {
                    com.example.tourplaceapp.api.models.ApiResponse<Void> apiResponse = response.body();
                    if (apiResponse.isSuccess()) {
                        Toast.makeText(OtpVerificationActivity.this, "OTP resent successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(OtpVerificationActivity.this, apiResponse.getMessage() != null ? apiResponse.getMessage() : "Failed to resend OTP", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(OtpVerificationActivity.this, "Failed to resend OTP", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<com.example.tourplaceapp.api.models.ApiResponse<Void>> call, Throwable t) {
                tvResendOtp.setEnabled(true);
                tvResendOtp.setText("Resend OTP");
                Toast.makeText(OtpVerificationActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}

