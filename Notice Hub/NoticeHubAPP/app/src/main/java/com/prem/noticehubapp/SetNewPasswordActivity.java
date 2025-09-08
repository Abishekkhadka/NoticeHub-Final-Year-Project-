package com.prem.noticehubapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;
import com.prem.noticehubapp.api.ApiService;
import com.prem.noticehubapp.api.RetrofitClient;
import com.prem.noticehubapp.request.ForgotPasswordUpdateRequest;
import com.prem.noticehubapp.request.PasswordUpdateRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SetNewPasswordActivity extends AppCompatActivity {

    private TextInputLayout newPasswordLayout, confirmPasswordLayout;
    private Button setPasswordButton;
    private ProgressBar progressBar;
    private String userEmail;
    private String mode; // To store the mode passed from the previous activity

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_new_password);

        userEmail = getIntent().getStringExtra("email");
        mode = getIntent().getStringExtra("mode");

        newPasswordLayout = findViewById(R.id.new_password_layout);
        confirmPasswordLayout = findViewById(R.id.confirm_password_layout);
        setPasswordButton = findViewById(R.id.set_password_button);
        progressBar = findViewById(R.id.progress_bar);

        EditText newPasswordEditText = newPasswordLayout.getEditText();
        EditText confirmPasswordEditText = confirmPasswordLayout.getEditText();

        setPasswordButton.setOnClickListener(view -> {
            String newPassword = newPasswordEditText.getText().toString();
            String confirmPassword = confirmPasswordEditText.getText().toString();

            if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Passwords field can't be empty.", Toast.LENGTH_SHORT).show();
            } else if (!newPassword.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match.", Toast.LENGTH_SHORT).show();
            } else {
                if ("new_user_password".equals(mode)) {
                    updateNewUserPassword(userEmail, newPassword);
                } else if ("forgot_password_reset".equals(mode)) {
                    updateForgotPassword(userEmail, newPassword);
                } else {
                    Toast.makeText(this, "Invalid password reset mode.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void updateNewUserPassword(String email, String newPassword) {
        showLoading(true);

        ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
        PasswordUpdateRequest request = new PasswordUpdateRequest(email, newPassword);

        Call<Void> call = apiService.updatePassword(request);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                showLoading(false);
                if (response.isSuccessful()) {
                    Toast.makeText(SetNewPasswordActivity.this, "Password updated successfully! Please login again.", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(SetNewPasswordActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    if (response.code() == 403) {
                        Toast.makeText(SetNewPasswordActivity.this, "Access Denied: You are not a new user.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(SetNewPasswordActivity.this, "Failed to update password: " + response.message(), Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                showLoading(false);
                Toast.makeText(SetNewPasswordActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateForgotPassword(String email, String newPassword) {
        showLoading(true);

        ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
        ForgotPasswordUpdateRequest request = new ForgotPasswordUpdateRequest(email, newPassword);

        Call<Void> call = apiService.updateForgotPassword(request);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                showLoading(false);
                if (response.isSuccessful()) {
                    Toast.makeText(SetNewPasswordActivity.this, "Password updated successfully! Please login again.", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(SetNewPasswordActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(SetNewPasswordActivity.this, "Failed to reset password: " + response.message(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                showLoading(false);
                Toast.makeText(SetNewPasswordActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            setPasswordButton.setEnabled(false);
        } else {
            progressBar.setVisibility(View.GONE);
            setPasswordButton.setEnabled(true);
        }
    }
}