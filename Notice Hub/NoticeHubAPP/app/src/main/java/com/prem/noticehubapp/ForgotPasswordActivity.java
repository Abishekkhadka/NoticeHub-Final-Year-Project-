package com.prem.noticehubapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.prem.noticehubapp.api.ApiService;
import com.prem.noticehubapp.api.RetrofitClient;
import com.prem.noticehubapp.request.ForgotPasswordRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText emailEditText;
    private Button sendOtpButton;
    private ProgressBar progressBar;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        emailEditText = findViewById(R.id.email_edittext);
        sendOtpButton = findViewById(R.id.send_otp_button);
        progressBar = findViewById(R.id.progress_bar);

        sendOtpButton.setOnClickListener(view -> {
            String email = emailEditText.getText().toString();
            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show();
            } else {
                sendOtpToEmail(email);
            }
        });
    }

    private void sendOtpToEmail(String email) {
        showLoading(true);

        ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
        ForgotPasswordRequest request = new ForgotPasswordRequest(email);
        Call<Void> call = apiService.forgotPassword(request);

        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                showLoading(false);
                if (response.isSuccessful()) {
                    Toast.makeText(ForgotPasswordActivity.this, "OTP sent to your email.", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(ForgotPasswordActivity.this, EmailVerificationActivity.class);
                    intent.putExtra("email", email);
                    startActivity(intent);
                    finish();
                } else if (response.code() == 404) {
                    Toast.makeText(ForgotPasswordActivity.this, "Invalid Email", Toast.LENGTH_SHORT).show();
                } else if (response.code() == 403) {
                    // Handle the case where login_status is NEW_USER
                    Toast.makeText(ForgotPasswordActivity.this, "You are a new user, please login first and reset your password", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(ForgotPasswordActivity.this, "Error: " + response.message(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                showLoading(false);
                Toast.makeText(ForgotPasswordActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            sendOtpButton.setEnabled(false);
        } else {
            progressBar.setVisibility(View.GONE);
            sendOtpButton.setEnabled(true);
        }
    }
}