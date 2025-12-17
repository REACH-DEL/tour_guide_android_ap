package com.example.tourplaceapp.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.tourplaceapp.R;
import com.example.tourplaceapp.api.ApiService;
import com.example.tourplaceapp.api.ApiClient;
import com.example.tourplaceapp.api.models.LoginRequest;
import com.example.tourplaceapp.utils.TokenManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText emailEditText;
    private EditText passwordEditText;
    private Button btnLogin;
    private boolean isPasswordVisible = false;
    private TokenManager tokenManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize ApiClient with context for token interceptor
        ApiClient.initialize(this);
        
        tokenManager = new TokenManager(this);
        apiService = ApiClient.getApiService();

        findViewById(R.id.iv_back).setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SplashActivity.class);
            startActivity(intent);
            finish();
        });
        
        emailEditText = findViewById(R.id.et_email);
        passwordEditText = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        TextView registerLink = findViewById(R.id.tv_register_link);
        TextView tvForgotPassword = findViewById(R.id.tv_forgot_password);

        com.google.android.material.textfield.TextInputLayout tilPassword = findViewById(R.id.til_password);
        tilPassword.setEndIconOnClickListener(v -> {
            if (isPasswordVisible) {
                passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                tilPassword.setEndIconDrawable(R.drawable.ic_eye_off);
            } else {
                passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                tilPassword.setEndIconDrawable(R.drawable.ic_eye);
            }
            isPasswordVisible = !isPasswordVisible;
            passwordEditText.setSelection(passwordEditText.getText().length());
        });

        btnLogin.setOnClickListener(v -> performLogin());
        tvForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });

        // Make "Register Now" clickable and blue
        String fullText = "Don't have an account? Register Now";
        SpannableString spannableString = new SpannableString(fullText);
        int startIndex = fullText.indexOf("Register Now");
        int endIndex = startIndex + "Register Now".length();
        
        spannableString.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.dark_blue_button)),
            startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        
        ClickableSpan clickableSpan = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        };
        spannableString.setSpan(clickableSpan, startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        
        registerLink.setText(spannableString);
        registerLink.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());
        registerLink.setHighlightColor(Color.TRANSPARENT);
    }


    private void performLogin() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (email.isEmpty()) {
            emailEditText.setError("Email is required");
            return;
        }

        if (password.isEmpty()) {
            passwordEditText.setError("Password is required");
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("Logging in...");

        LoginRequest request = new LoginRequest(email, password);
        Call<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.AuthResponse>> call = apiService.login(request);

        call.enqueue(new Callback<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.AuthResponse>>() {
            @Override
            public void onResponse(@NonNull Call<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.AuthResponse>> call, @NonNull Response<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.AuthResponse>> response) {
                btnLogin.setEnabled(true);
                btnLogin.setText("ចូលគណនី");

                if (response.isSuccessful() && response.body() != null) {
                    com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.AuthResponse> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getPayload() != null) {
                        com.example.tourplaceapp.api.models.AuthResponse authResponse = apiResponse.getPayload();
                        
                        // Save token and user info (raw token, interceptor will prefix)
                        tokenManager.saveToken(authResponse.getAccessToken());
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

                        Toast.makeText(LoginActivity.this, "Login successful", Toast.LENGTH_SHORT).show();
                        
                        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, apiResponse.getMessage() != null ? apiResponse.getMessage() : "Login failed", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMsg = "Login failed";
                    if (response.errorBody() != null) {
                        try {
                            errorMsg = response.errorBody().string();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    Toast.makeText(LoginActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<com.example.tourplaceapp.api.models.ApiResponse<com.example.tourplaceapp.api.models.AuthResponse>> call, @NonNull Throwable t) {
                btnLogin.setEnabled(true);
                btnLogin.setText("ចូលគណនី");
                Toast.makeText(LoginActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(LoginActivity.this, SplashActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
