package com.example.tourplaceapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tourplaceapp.R;
import com.example.tourplaceapp.api.ApiClient;
import com.example.tourplaceapp.api.ApiService;
import com.example.tourplaceapp.api.models.ApiResponse;
import com.example.tourplaceapp.api.models.ForgotPasswordRequest;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputEditText etEmail;
    private MaterialButton btnNext;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        // Initialize ApiClient
        ApiClient.initialize(this);
        apiService = ApiClient.getApiService();

        findViewById(R.id.iv_back).setOnClickListener(v -> finish());
        findViewById(R.id.tv_back_to_signin).setOnClickListener(v -> finish());

        etEmail = findViewById(R.id.et_email);
        btnNext = findViewById(R.id.btn_next);

        btnNext.setOnClickListener(v -> sendOtp());
    }

    private void sendOtp() {
        String email = etEmail.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            ((TextInputLayout) findViewById(R.id.til_email)).setError("Email is required");
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            ((TextInputLayout) findViewById(R.id.til_email)).setError("Please enter a valid email");
            return;
        }

        ((TextInputLayout) findViewById(R.id.til_email)).setError(null);
        btnNext.setEnabled(false);
        btnNext.setText("Sending...");

        ForgotPasswordRequest request = new ForgotPasswordRequest(email);
        apiService.forgotPassword(request).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                btnNext.setEnabled(true);
                btnNext.setText("Next");

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(ForgotPasswordActivity.this, "OTP sent to your email", Toast.LENGTH_SHORT).show();
                    
                    // Navigate to OTP verification screen
                    Intent intent = new Intent(ForgotPasswordActivity.this, ForgotPasswordOtpActivity.class);
                    intent.putExtra("email", email);
                    startActivity(intent);
                } else {
                    String errorMsg = "Failed to send OTP";
                    if (response.body() != null && response.body().getMessage() != null) {
                        errorMsg = response.body().getMessage();
                    }
                    Toast.makeText(ForgotPasswordActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                btnNext.setEnabled(true);
                btnNext.setText("Next");
                Toast.makeText(ForgotPasswordActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}

