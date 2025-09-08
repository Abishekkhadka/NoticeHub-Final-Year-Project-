package com.prem.noticehubapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.view.View; // Import View
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.prem.noticehubapp.util.TokenManager;

public class SplashScreenActivity extends AppCompatActivity {

    private static final int SPLASH_SCREEN_TIMEOUT = 2000;
    private TokenManager tokenManager;
    private ActivityResultLauncher<String> requestPermissionLauncher;
    private ProgressBar progressBar; // NEW: Declare ProgressBar

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);

        progressBar = findViewById(R.id.splash_progress_bar); // NEW: Initialize ProgressBar

        tokenManager = new TokenManager(this);

        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(), isGranted -> {
                    if (isGranted) {
                        Toast.makeText(this, "Notification permission granted!", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Notifications may not be shown.", Toast.LENGTH_SHORT).show();
                    }
                    startNextActivity();
                });

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED) {
                startNextActivity();
            } else {
                requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS);
            }
        } else {
            startNextActivity();
        }
    }

    private void startNextActivity() {
        // Show progress bar before the delay
        progressBar.setVisibility(View.VISIBLE);

        new Handler().postDelayed(() -> {
            progressBar.setVisibility(View.GONE); // Hide progress bar after delay

            if (tokenManager.getAuthToken() != null) {
                String role = tokenManager.getUserRole();
                if ("TEACHER".equalsIgnoreCase(role)) {
                    startActivity(new Intent(SplashScreenActivity.this, TeacherDashboardActivity.class));
                } else if ("STUDENT".equalsIgnoreCase(role)) {
                    startActivity(new Intent(SplashScreenActivity.this, StudentDashboardActivity.class));
                } else {
                    startActivity(new Intent(SplashScreenActivity.this, LoginActivity.class));
                }
            } else {
                startActivity(new Intent(SplashScreenActivity.this, LoginActivity.class));
            }
            finish();
        }, SPLASH_SCREEN_TIMEOUT);
    }
}