package com.example.tourplaceapp.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tourplaceapp.R;
import com.example.tourplaceapp.api.ApiClient;
import com.example.tourplaceapp.api.ApiService;
import com.example.tourplaceapp.api.models.ApiResponse;
import com.example.tourplaceapp.api.models.ForgotPasswordRequest;
import com.example.tourplaceapp.api.models.OtpStatusResponse;
import com.google.android.material.button.MaterialButton;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForgotPasswordOtpActivity extends AppCompatActivity {

    private EditText etOtp1, etOtp2, etOtp3, etOtp4, etOtp5, etOtp6;
    private MaterialButton btnVerify;
    private TextView tvResendOtp;
    private String email;
    private ApiService apiService;
    private CountDownTimer resendTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password_otp);

        email = getIntent().getStringExtra("email");
        if (email == null) {
            Toast.makeText(this, "Email not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize ApiClient
        ApiClient.initialize(this);
        apiService = ApiClient.getApiService();

        findViewById(R.id.iv_back).setOnClickListener(v -> finish());

        etOtp1 = findViewById(R.id.et_otp_1);
        etOtp2 = findViewById(R.id.et_otp_2);
        etOtp3 = findViewById(R.id.et_otp_3);
        etOtp4 = findViewById(R.id.et_otp_4);
        etOtp5 = findViewById(R.id.et_otp_5);
        etOtp6 = findViewById(R.id.et_otp_6);
        btnVerify = findViewById(R.id.btn_verify);
        tvResendOtp = findViewById(R.id.tv_resend_otp);

        TextView tvDescription = findViewById(R.id.tv_description);
        tvDescription.setText("Enter the 6-digit code we sent to " + email);

        setupOtpInputs();
        btnVerify.setOnClickListener(v -> verifyOtp());
        tvResendOtp.setOnClickListener(v -> resendOtp());

        // Initially disable verify button
        btnVerify.setEnabled(false);
        
        // Add text watchers to enable button when all fields are filled
        addOtpTextWatchers();
        
        // Check OTP status and start countdown timer
        checkOtpStatus();
    }

    private void setupOtpInputs() {
        etOtp1.setOnKeyListener(new OtpKeyListener(etOtp1, null));
        etOtp2.setOnKeyListener(new OtpKeyListener(etOtp2, etOtp1));
        etOtp3.setOnKeyListener(new OtpKeyListener(etOtp3, etOtp2));
        etOtp4.setOnKeyListener(new OtpKeyListener(etOtp4, etOtp3));
        etOtp5.setOnKeyListener(new OtpKeyListener(etOtp5, etOtp4));
        etOtp6.setOnKeyListener(new OtpKeyListener(etOtp6, etOtp5));

        // Focus first field
        etOtp1.requestFocus();
    }
    
    private void addOtpTextWatchers() {
        TextWatcher otpWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                checkOtpComplete();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };
        
        etOtp1.addTextChangedListener(new OtpTextWatcher(etOtp1, etOtp2));
        etOtp1.addTextChangedListener(otpWatcher);
        etOtp2.addTextChangedListener(new OtpTextWatcher(etOtp2, etOtp3));
        etOtp2.addTextChangedListener(otpWatcher);
        etOtp3.addTextChangedListener(new OtpTextWatcher(etOtp3, etOtp4));
        etOtp3.addTextChangedListener(otpWatcher);
        etOtp4.addTextChangedListener(new OtpTextWatcher(etOtp4, etOtp5));
        etOtp4.addTextChangedListener(otpWatcher);
        etOtp5.addTextChangedListener(new OtpTextWatcher(etOtp5, etOtp6));
        etOtp5.addTextChangedListener(otpWatcher);
        etOtp6.addTextChangedListener(new OtpTextWatcher(etOtp6, null));
        etOtp6.addTextChangedListener(otpWatcher);
    }
    
    private void checkOtpComplete() {
        boolean isComplete = etOtp1.getText().length() == 1 &&
                            etOtp2.getText().length() == 1 &&
                            etOtp3.getText().length() == 1 &&
                            etOtp4.getText().length() == 1 &&
                            etOtp5.getText().length() == 1 &&
                            etOtp6.getText().length() == 1;
        btnVerify.setEnabled(isComplete);
    }

    private class OtpTextWatcher implements TextWatcher {
        private EditText current;
        private EditText next;

        OtpTextWatcher(EditText current, EditText next) {
            this.current = current;
            this.next = next;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            if (s.length() == 1 && next != null) {
                next.requestFocus();
            }
        }

        @Override
        public void afterTextChanged(Editable s) {}
    }

    private class OtpKeyListener implements View.OnKeyListener {
        private EditText current;
        private EditText previous;

        OtpKeyListener(EditText current, EditText previous) {
            this.current = current;
            this.previous = previous;
        }

        @Override
        public boolean onKey(View v, int keyCode, KeyEvent event) {
            if (keyCode == KeyEvent.KEYCODE_DEL && event.getAction() == KeyEvent.ACTION_DOWN) {
                if (current.getText().length() == 0 && previous != null) {
                    previous.requestFocus();
                    previous.setText("");
                    return true;
                }
            }
            return false;
        }
    }

    private void verifyOtp() {
        String otp = etOtp1.getText().toString() +
                     etOtp2.getText().toString() +
                     etOtp3.getText().toString() +
                     etOtp4.getText().toString() +
                     etOtp5.getText().toString() +
                     etOtp6.getText().toString();

        if (otp.length() != 6) {
            Toast.makeText(this, "Please enter the complete 6-digit code", Toast.LENGTH_SHORT).show();
            return;
        }

        btnVerify.setEnabled(false);
        btnVerify.setText("Verifying...");

        // Navigate to reset password screen with email and OTP
        Intent intent = new Intent(ForgotPasswordOtpActivity.this, ResetPasswordActivity.class);
        intent.putExtra("email", email);
        intent.putExtra("otp", otp);
        startActivity(intent);
        finish();
    }

    private void resendOtp() {
        if (resendTimer != null) {
            return; // Timer is still running
        }

        tvResendOtp.setEnabled(false);
        tvResendOtp.setText("Resending...");

        ForgotPasswordRequest request = new ForgotPasswordRequest(email);
        apiService.forgotPassword(request).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Toast.makeText(ForgotPasswordOtpActivity.this, "OTP resent successfully", Toast.LENGTH_SHORT).show();
                    // Check OTP status again to get new remaining time
                    checkOtpStatus();
                } else {
                    tvResendOtp.setEnabled(true);
                    tvResendOtp.setText("Didn't receive the code? Resend OTP");
                    Toast.makeText(ForgotPasswordOtpActivity.this, "Failed to resend OTP", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                tvResendOtp.setEnabled(true);
                tvResendOtp.setText("Didn't receive the code? Resend OTP");
                Toast.makeText(ForgotPasswordOtpActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkOtpStatus() {
        ForgotPasswordRequest request = new ForgotPasswordRequest(email);
        apiService.getOtpStatus(request).enqueue(new Callback<ApiResponse<OtpStatusResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<OtpStatusResponse>> call, Response<ApiResponse<OtpStatusResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    OtpStatusResponse status = response.body().getPayload();
                    if (status != null && status.isHasOtp() && status.getRemainingSeconds() > 0) {
                        // Start timer with actual remaining seconds from API
                        startResendTimer(status.getRemainingSeconds() * 1000);
                    } else {
                        // OTP expired or not found, allow resend immediately
                        tvResendOtp.setEnabled(true);
                        tvResendOtp.setText("Didn't receive the code? Resend OTP");
                    }
                } else {
                    // If status check fails, use default 2 minutes
                    startResendTimer(120000);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<OtpStatusResponse>> call, Throwable t) {
                // If status check fails, use default 2 minutes
                startResendTimer(120000);
            }
        });
    }

    private void startResendTimer(long durationMillis) {
        stopResendTimer();
        resendTimer = new CountDownTimer(durationMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long seconds = millisUntilFinished / 1000;
                tvResendOtp.setText("Resend OTP in " + seconds + "s");
            }

            @Override
            public void onFinish() {
                tvResendOtp.setEnabled(true);
                tvResendOtp.setText("Didn't receive the code? Resend OTP");
                resendTimer = null;
            }
        }.start();
    }

    private void stopResendTimer() {
        if (resendTimer != null) {
            resendTimer.cancel();
            resendTimer = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopResendTimer();
    }
}

