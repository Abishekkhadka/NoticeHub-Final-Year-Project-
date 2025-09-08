package com.prem.noticehubapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.messaging.FirebaseMessaging;
import com.prem.noticehubapp.api.ApiService;
import com.prem.noticehubapp.api.RetrofitClient;
import com.prem.noticehubapp.dto.FcmTokenRequestDto;
import com.prem.noticehubapp.request.LoginRequest;
import com.prem.noticehubapp.response.JwtResponse;
import com.prem.noticehubapp.util.TokenManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvForgotPassword;
    private ProgressBar progressBar;
    private ApiService apiService;
    private TokenManager tokenManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
        tokenManager = new TokenManager(this);

        etEmail = findViewById(R.id.email_edittext);
        etPassword = findViewById(R.id.password_edittext);
        btnLogin = findViewById(R.id.login_button);
        progressBar = findViewById(R.id.progressBar);
        tvForgotPassword = findViewById(R.id.forgot_password);

        btnLogin.setOnClickListener(v -> login());

        tvForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
    }

    private void login() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password.", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        LoginRequest loginRequest = new LoginRequest(email, password);
        apiService.loginUser(loginRequest).enqueue(new Callback<JwtResponse>() {
            @Override
            public void onResponse(@NonNull Call<JwtResponse> call, @NonNull Response<JwtResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    JwtResponse jwtResponse = response.body();

                    // --- Start of FIX ---
                    // Check login_status from the response
                    if ("NEW_USER".equalsIgnoreCase(jwtResponse.getLogin_status())) {
                        showLoading(false);
                        Toast.makeText(LoginActivity.this, "Please set your new password.", Toast.LENGTH_LONG).show();
                        Intent intent = new Intent(LoginActivity.this, SetNewPasswordActivity.class);
                        intent.putExtra("email", jwtResponse.getEmail());
                        intent.putExtra("mode", "new_user_password");
                        startActivity(intent);
                        finish();
                        return; // Exit the method
                    }
                    // --- End of FIX ---

                    // If not a new user, proceed with normal login flow
                    tokenManager.saveAuthToken(jwtResponse.getToken());
                    tokenManager.saveUserRole(jwtResponse.getRole());
                    Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();

                    FirebaseMessaging.getInstance().getToken()
                            .addOnCompleteListener(task -> {
                                if (!task.isSuccessful()) {
                                    Log.w("LoginActivity", "Fetching FCM registration token failed", task.getException());
                                    return;
                                }
                                String fcmToken = task.getResult();
                                ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
                                apiService.saveFcmToken("Bearer " + jwtResponse.getToken(), new FcmTokenRequestDto(fcmToken))
                                        .enqueue(new Callback<Void>() {
                                            @Override
                                            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                                                if (response.isSuccessful()) {
                                                    Log.d("LoginActivity", "FCM token sent to backend successfully.");
                                                } else {
                                                    Log.e("LoginActivity", "Failed to send FCM token. Code: " + response.code());
                                                }
                                            }

                                            @Override
                                            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                                                Log.e("LoginActivity", "Error sending FCM token.", t);
                                            }
                                        });
                            });

                    if ("TEACHER".equalsIgnoreCase(jwtResponse.getRole())) {
                        startActivity(new Intent(LoginActivity.this, TeacherDashboardActivity.class));
                    } else if ("STUDENT".equalsIgnoreCase(jwtResponse.getRole())) {
                        startActivity(new Intent(LoginActivity.this, StudentDashboardActivity.class));
                    }
                    showLoading(false);
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, "Login failed. Check your credentials.", Toast.LENGTH_SHORT).show();
                    showLoading(false);
                }
            }

            @Override
            public void onFailure(@NonNull Call<JwtResponse> call, @NonNull Throwable t) {
                Toast.makeText(LoginActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                showLoading(false);
            }
        });
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            btnLogin.setEnabled(false);
        } else {
            progressBar.setVisibility(View.GONE);
            btnLogin.setEnabled(true);
        }
    }
}