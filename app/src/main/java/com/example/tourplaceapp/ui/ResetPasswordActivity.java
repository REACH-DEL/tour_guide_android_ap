package com.example.tourplaceapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tourplaceapp.R;
import com.example.tourplaceapp.api.ApiClient;
import com.example.tourplaceapp.api.ApiService;
import com.example.tourplaceapp.api.models.ApiResponse;
import com.example.tourplaceapp.api.models.ResetPasswordRequest;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.regex.Pattern;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResetPasswordActivity extends AppCompatActivity {

    private TextInputEditText etNewPassword, etConfirmPassword;
    private TextInputLayout tilNewPassword, tilConfirmPassword;
    private MaterialButton btnResetPassword;
    private TextView ivReq8Chars, ivReqUppercase, ivReqNumber;
    private TextView tvReq8Chars, tvReqUppercase, tvReqNumber;
    private String email, otp;
    private ApiService apiService;

    private static final Pattern UPPERCASE_PATTERN = Pattern.compile(".*[A-Z].*");
    private static final Pattern NUMBER_PATTERN = Pattern.compile(".*[0-9].*");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        email = getIntent().getStringExtra("email");
        otp = getIntent().getStringExtra("otp");

        if (email == null || otp == null) {
            Toast.makeText(this, "Missing required information", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize ApiClient
        ApiClient.initialize(this);
        apiService = ApiClient.getApiService();

        findViewById(R.id.iv_back).setOnClickListener(v -> finish());

        etNewPassword = findViewById(R.id.et_new_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);
        tilNewPassword = findViewById(R.id.til_new_password);
        tilConfirmPassword = findViewById(R.id.til_confirm_password);
        btnResetPassword = findViewById(R.id.btn_reset_password);

        ivReq8Chars = findViewById(R.id.iv_req_8chars);
        ivReqUppercase = findViewById(R.id.iv_req_uppercase);
        ivReqNumber = findViewById(R.id.iv_req_number);
        tvReq8Chars = findViewById(R.id.tv_req_8chars);
        tvReqUppercase = findViewById(R.id.tv_req_uppercase);
        tvReqNumber = findViewById(R.id.tv_req_number);

        etNewPassword.addTextChangedListener(new PasswordWatcher());
        btnResetPassword.setOnClickListener(v -> resetPassword());
        
        // Initially disable button
        btnResetPassword.setEnabled(false);
        btnResetPassword.setAlpha(0.6f);
    }

    private class PasswordWatcher implements TextWatcher {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            String password = s.toString();
            updatePasswordRequirements(password);
        }

        @Override
        public void afterTextChanged(Editable s) {}
    }

    private void updatePasswordRequirements(String password) {
        // At least 8 characters
        boolean has8Chars = password.length() >= 8;
        updateRequirement(has8Chars, ivReq8Chars, tvReq8Chars);

        // One uppercase letter
        boolean hasUppercase = UPPERCASE_PATTERN.matcher(password).matches();
        updateRequirement(hasUppercase, ivReqUppercase, tvReqUppercase);

        // One number
        boolean hasNumber = NUMBER_PATTERN.matcher(password).matches();
        updateRequirement(hasNumber, ivReqNumber, tvReqNumber);

        // Update button state
        boolean allValid = has8Chars && hasUppercase && hasNumber;
        btnResetPassword.setEnabled(allValid);
        btnResetPassword.setAlpha(allValid ? 1.0f : 0.6f);
    }

    private void updateRequirement(boolean isValid, TextView icon, TextView text) {
        if (isValid) {
            icon.setText("✓");
            icon.setTextColor(getResources().getColor(R.color.primary, null));
            text.setTextColor(getResources().getColor(R.color.text_primary, null));
        } else {
            icon.setText("○");
            icon.setTextColor(getResources().getColor(R.color.text_muted, null));
            text.setTextColor(getResources().getColor(R.color.text_muted, null));
        }
    }

    private void resetPassword() {
        String newPassword = etNewPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (TextUtils.isEmpty(newPassword)) {
            tilNewPassword.setError("Password is required");
            return;
        }

        if (newPassword.length() < 8) {
            tilNewPassword.setError("Password must be at least 8 characters");
            return;
        }

        if (!UPPERCASE_PATTERN.matcher(newPassword).matches()) {
            tilNewPassword.setError("Password must contain at least one uppercase letter");
            return;
        }

        if (!NUMBER_PATTERN.matcher(newPassword).matches()) {
            tilNewPassword.setError("Password must contain at least one number");
            return;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            tilConfirmPassword.setError("Please confirm your password");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            tilConfirmPassword.setError("Passwords do not match");
            return;
        }

        tilNewPassword.setError(null);
        tilConfirmPassword.setError(null);

        btnResetPassword.setEnabled(false);
        btnResetPassword.setText("Resetting...");

        ResetPasswordRequest request = new ResetPasswordRequest(email, otp, newPassword);
        apiService.resetPassword(request).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                btnResetPassword.setEnabled(true);
                btnResetPassword.setText("Reset Password");

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(ResetPasswordActivity.this, "Password reset successfully", Toast.LENGTH_SHORT).show();
                    
                    // Navigate back to login
                    Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    String errorMsg = "Failed to reset password";
                    if (response.body() != null && response.body().getMessage() != null) {
                        errorMsg = response.body().getMessage();
                    }
                    Toast.makeText(ResetPasswordActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                btnResetPassword.setEnabled(true);
                btnResetPassword.setText("Reset Password");
                Toast.makeText(ResetPasswordActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}

