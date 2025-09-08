package com.prem.noticehubapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.prem.noticehubapp.fragment.ProfileFragment;
import com.prem.noticehubapp.fragment.TeacherHomeFragment;
import com.prem.noticehubapp.fragment.TeacherNoticeFragment; // You will need to create this fragment

public class TeacherDashboardActivity extends AppCompatActivity {

    private TeacherHomeFragment homeFragment;
    private TeacherNoticeFragment noticesFragment;
    private ProfileFragment profileFragment;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_dashboard);

        bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Initialize fragments
        homeFragment = new TeacherHomeFragment();
        noticesFragment = new TeacherNoticeFragment();
        profileFragment = new ProfileFragment();

        // Set default fragment to Home
        setCurrentFragment(homeFragment);
        bottomNavigationView.setSelectedItemId(R.id.navigation_home);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.navigation_home) {
                selectedFragment = homeFragment;
            } else if (itemId == R.id.navigation_notices) {
                selectedFragment = noticesFragment;
            } else if (itemId == R.id.navigation_profile) {
                selectedFragment = profileFragment;
            }

            if (selectedFragment != null) {
                setCurrentFragment(selectedFragment);
                return true;
            }
            return false;
        });
    }

    private void setCurrentFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
