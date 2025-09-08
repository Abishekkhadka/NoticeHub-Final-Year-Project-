package com.prem.noticehubapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.prem.noticehubapp.api.ApiService;
import com.prem.noticehubapp.api.RetrofitClient;
import com.prem.noticehubapp.request.ForgotPasswordRequest;
import com.prem.noticehubapp.request.VerifyOtpRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EmailVerificationActivity extends AppCompatActivity {

    private EditText otpEditText;
    private Button verifyOtpButton;
    private TextView resendOtpTextView;
    private ProgressBar progressBar;
    private String userEmail;
    private CountDownTimer resendTimer;
    private static final long TIMER_DURATION = 60000; // 60 seconds in milliseconds
    private boolean isTimerRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_email_verification);

        userEmail = getIntent().getStringExtra("email");

        otpEditText = findViewById(R.id.et_otp);
        verifyOtpButton = findViewById(R.id.btn_verify_otp);
        resendOtpTextView = findViewById(R.id.resend_otp);
        progressBar = findViewById(R.id.progress_bar);

        startResendTimer();

        verifyOtpButton.setOnClickListener(view -> {
            String otp = otpEditText.getText().toString();
            if (otp.isEmpty() || otp.length() != 6) {
                Toast.makeText(this, "Please enter a valid 6-digit OTP", Toast.LENGTH_SHORT).show();
            } else {
                verifyOtp(userEmail, otp);
            }
        });

        resendOtpTextView.setOnClickListener(view -> {
            if (!isTimerRunning) {
                resendOtp(userEmail);
                startResendTimer();
            } else {
                Toast.makeText(this, "Please wait for the timer to finish before resending.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startResendTimer() {
        isTimerRunning = true;
        resendOtpTextView.setEnabled(false); // Disable resend button
        resendOtpTextView.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray));
        resendTimer = new CountDownTimer(TIMER_DURATION, 1000) {
            public void onTick(long millisUntilFinished) {
                resendOtpTextView.setText("Resend OTP in " + (millisUntilFinished / 1000) + "s");
            }

            public void onFinish() {
                isTimerRunning = false;
                resendOtpTextView.setEnabled(true); // Enable resend button
                resendOtpTextView.setTextColor(ContextCompat.getColor(EmailVerificationActivity.this, R.color.app_link_blue));
                resendOtpTextView.setText(R.string.didn_t_recieve_the_otp_resend);
            }
        }.start();
    }

    private void verifyOtp(String email, String otp) {
        showLoading(true);

        ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
        VerifyOtpRequest request = new VerifyOtpRequest(email, otp);
        Call<Void> call = apiService.verifyOtp(request);

        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                showLoading(false);
                if (response.isSuccessful()) {
                    Toast.makeText(EmailVerificationActivity.this, "OTP verified successfully!", Toast.LENGTH_SHORT).show();
                    if (resendTimer != null) {
                        resendTimer.cancel();
                    }
                    Intent intent = new Intent(EmailVerificationActivity.this, SetNewPasswordActivity.class);
                    intent.putExtra("email", userEmail);
                    intent.putExtra("mode", "forgot_password_reset");
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(EmailVerificationActivity.this, "Invalid OTP. Please try again.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                showLoading(false);
                Toast.makeText(EmailVerificationActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void resendOtp(String email) {
        showLoading(true);

        ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
        ForgotPasswordRequest request = new ForgotPasswordRequest(email);
        Call<Void> call = apiService.forgotPassword(request);

        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                showLoading(false);
                if (response.isSuccessful()) {
                    Toast.makeText(EmailVerificationActivity.this, "New OTP sent successfully!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(EmailVerificationActivity.this, "Failed to resend OTP.", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                showLoading(false);
                Toast.makeText(EmailVerificationActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            verifyOtpButton.setEnabled(false);
            resendOtpTextView.setEnabled(false);
        } else {
            progressBar.setVisibility(View.GONE);
            verifyOtpButton.setEnabled(true);
            // The resend button's state is managed by the timer, so we only need to re-enable it if the timer isn't running.
            if (!isTimerRunning) {
                resendOtpTextView.setEnabled(true);
            }
        }
    }
}