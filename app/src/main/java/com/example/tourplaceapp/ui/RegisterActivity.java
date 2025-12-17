package com.example.tourplaceapp.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tourplaceapp.R;
import com.example.tourplaceapp.api.ApiService;
import com.example.tourplaceapp.api.ApiClient;
import com.example.tourplaceapp.api.models.RegisterRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etEmail;
    private EditText passwordEditText;
    private EditText confirmPasswordEditText;
    private Button btnRegister;
    private boolean isPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize ApiClient with context for token interceptor
        ApiClient.initialize(this);
        
        apiService = ApiClient.getApiService();

        findViewById(R.id.iv_back).setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
        
        etUsername = findViewById(R.id.et_username);
        etEmail = findViewById(R.id.et_email);
        passwordEditText = findViewById(R.id.et_password);
        confirmPasswordEditText = findViewById(R.id.et_confirm_password);
        btnRegister = findViewById(R.id.btn_register);
        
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

        com.google.android.material.textfield.TextInputLayout tilConfirmPassword = findViewById(R.id.til_confirm_password);
        tilConfirmPassword.setEndIconOnClickListener(v -> {
            if (isConfirmPasswordVisible) {
                confirmPasswordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                tilConfirmPassword.setEndIconDrawable(R.drawable.ic_eye_off);
            } else {
                confirmPasswordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                tilConfirmPassword.setEndIconDrawable(R.drawable.ic_eye);
            }
            isConfirmPasswordVisible = !isConfirmPasswordVisible;
            confirmPasswordEditText.setSelection(confirmPasswordEditText.getText().length());
        });

        btnRegister.setOnClickListener(v -> performRegister());

        // Make "Login Now" clickable and blue
        TextView loginLink = findViewById(R.id.tv_login_link);
        String fullText = "Already have an account? Login Now";
        SpannableString spannableString = new SpannableString(fullText);
        int startIndex = fullText.indexOf("Login Now");
        int endIndex = startIndex + "Login Now".length();
        
        if (startIndex >= 0) {
            spannableString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.dark_blue_button)), 
                startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            
            ClickableSpan clickableSpan = new ClickableSpan() {
                @Override
                public void onClick(android.view.View widget) {
                    Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                }
            };
            spannableString.setSpan(clickableSpan, startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        
        loginLink.setText(spannableString);
        loginLink.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());
        loginLink.setHighlightColor(Color.TRANSPARENT);
    }

    private void performRegister() {
        String fullName = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();

        if (fullName.isEmpty()) {
            etUsername.setError("Username is required");
            return;
        }

        if (email.isEmpty()) {
            etEmail.setError("Email is required");
            return;
        }

        if (password.isEmpty()) {
            passwordEditText.setError("Password is required");
            return;
        }

        if (password.length() < 6) {
            passwordEditText.setError("Password must be at least 6 characters");
            return;
        }

        if (!password.equals(confirmPassword)) {
            confirmPasswordEditText.setError("Passwords do not match");
            return;
        }

        btnRegister.setEnabled(false);
        btnRegister.setText("Registering...");

        RegisterRequest request = new RegisterRequest(fullName, email, password);
        Call<com.example.tourplaceapp.api.models.ApiResponse<Void>> call = apiService.register(request);

        call.enqueue(new Callback<com.example.tourplaceapp.api.models.ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<com.example.tourplaceapp.api.models.ApiResponse<Void>> call, Response<com.example.tourplaceapp.api.models.ApiResponse<Void>> response) {
                btnRegister.setEnabled(true);
                btnRegister.setText("ចូលគណនី");

                if (response.isSuccessful() && response.body() != null) {
                    com.example.tourplaceapp.api.models.ApiResponse<Void> apiResponse = response.body();
                    if (apiResponse.isSuccess()) {
                        Toast.makeText(RegisterActivity.this, "OTP sent to your email", Toast.LENGTH_SHORT).show();
                        
                        // Navigate to OTP verification
                        Intent intent = new Intent(RegisterActivity.this, OtpVerificationActivity.class);
                        intent.putExtra("email", email);
                        intent.putExtra("fullName", fullName);
                        intent.putExtra("password", password);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(RegisterActivity.this, apiResponse.getMessage() != null ? apiResponse.getMessage() : "Registration failed", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMsg = "Registration failed";
                    if (response.errorBody() != null) {
                        try {
                            errorMsg = response.errorBody().string();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    Toast.makeText(RegisterActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<com.example.tourplaceapp.api.models.ApiResponse<Void>> call, Throwable t) {
                btnRegister.setEnabled(true);
                btnRegister.setText("ចូលគណនី");
                Toast.makeText(RegisterActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}

