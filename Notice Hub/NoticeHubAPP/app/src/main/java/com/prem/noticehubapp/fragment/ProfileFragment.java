package com.prem.noticehubapp.fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;
import android.widget.EditText;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.prem.noticehubapp.LoginActivity;
import com.prem.noticehubapp.R;
import com.prem.noticehubapp.api.ApiService;
import com.prem.noticehubapp.api.RetrofitClient;
import com.prem.noticehubapp.request.ChangePasswordRequest;
import com.prem.noticehubapp.request.ChangeEmailRequest;
import com.prem.noticehubapp.request.VerifyNewEmailRequest;
import com.prem.noticehubapp.response.UserProfileResponse;
import com.prem.noticehubapp.util.TokenManager;
 // Assuming this exists now or is handled otherwise

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    public ProfileFragment() {
        // Required empty public constructor
    }

    private TextView tvFullName, tvEmail, tvPhone, tvContactUs, tvAboutUs;
    private ProgressBar mainProgressBar;
    private TokenManager tokenManager;
    private String currentUserEmail;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tokenManager = new TokenManager(requireContext());

        tvFullName = view.findViewById(R.id.tvFullName);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvPhone = view.findViewById(R.id.tvPhone);
        Button btnLogOut = view.findViewById(R.id.btnLogOut);
        TextView tvChangePassword = view.findViewById(R.id.tvChangePass);
        TextView tvChangeEmail = view.findViewById(R.id.tvChangeEmail);
        mainProgressBar = view.findViewById(R.id.progress_bar);
        tvContactUs = view.findViewById(R.id.tvContactUs);
        tvAboutUs = view.findViewById(R.id.tvAboutUs);



        fetchUserProfile();

        // UPDATED: Call a new logout method that handles API call
        btnLogOut.setOnClickListener(v -> logoutUser());

        tvChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        tvChangeEmail.setOnClickListener(v -> showChangeEmailDialog());
        tvContactUs.setOnClickListener(v -> showContactUsDialog());
        tvAboutUs.setOnClickListener(v -> showAboutUsDialog());
    }

    private void showAboutUsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.about_us_dialog, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        // Optional: Make dialog background transparent
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        }
        TextView tvBackBtn = dialogView.findViewById(R.id.tvBackBtn);

        tvBackBtn.setOnClickListener(v -> dialog.dismiss());
        dialog.show();

    }

    private void showContactUsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.contact_us_dialog, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        // Optional: Make dialog background transparent
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        }
        TextView tvBackBtn = dialogView.findViewById(R.id.tvBackBtn);

        tvBackBtn.setOnClickListener(v -> dialog.dismiss());
        dialog.show();

    }

    // NEW: Method to handle logout and API call
    private void logoutUser() {
        String token = tokenManager.getAuthToken();
        if (token != null) {
            ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
            apiService.clearFcmToken("Bearer " + token).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    // Even if the API call fails, we should still log the user out locally
                    completeLogout();
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    // Log the error but proceed with local logout
                    Log.e("ProfileFragment", "Failed to clear FCM token on backend.", t);
                    completeLogout();
                }
            });
        } else {
            completeLogout();
        }
    }

    // NEW: Helper method to perform the local logout actions
    private void completeLogout() {
        tokenManager.clearAuthToken();
        Toast.makeText(requireContext(), "Logged out successfully!", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }

    private void fetchUserProfile() {
        showLoading(true, mainProgressBar);
        String token = tokenManager.getAuthToken();

        if (token == null) {
            Toast.makeText(requireContext(), "Authentication token not found. Please log in again.", Toast.LENGTH_SHORT).show();
            showLoading(false, mainProgressBar);
            return;
        }

        ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
        Call<UserProfileResponse> call = apiService.getUserProfile("Bearer " + token);

        call.enqueue(new Callback<UserProfileResponse>() {
            @Override
            public void onResponse(Call<UserProfileResponse> call, Response<UserProfileResponse> response) {
                showLoading(false, mainProgressBar);
                if (response.isSuccessful() && response.body() != null) {
                    UserProfileResponse profile = response.body();
                    tvFullName.setText(profile.getFullName());
                    tvEmail.setText(profile.getEmail());
                    tvPhone.setText(profile.getContact());
                    currentUserEmail = profile.getEmail();
                } else {
                    Toast.makeText(requireContext(), "Failed to fetch profile: " + response.message(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<UserProfileResponse> call, Throwable t) {
                showLoading(false, mainProgressBar);
                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showChangePasswordDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.change_password_dialog, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        // Optional: Make dialog background transparent
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }


        TextView tvBackBtn = dialogView.findViewById(R.id.tvBackBtn);
        EditText etCurrentPass = dialogView.findViewById(R.id.current_pass);
        EditText etNewPass = dialogView.findViewById(R.id.new_pass);
        EditText etConfirmPass = dialogView.findViewById(R.id.confirm_pass);
        Button btnUpdatePass = dialogView.findViewById(R.id.btnUpdatePass);
        ProgressBar dialogProgressBar = dialogView.findViewById(R.id.progress_bar);

        tvBackBtn.setOnClickListener(v -> dialog.dismiss());

        btnUpdatePass.setOnClickListener(v -> {
            String currentPass = etCurrentPass.getText().toString();
            String newPass = etNewPass.getText().toString();
            String confirmPass = etConfirmPass.getText().toString();

            if (currentPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            } else if (!newPass.equals(confirmPass)) {
                Toast.makeText(requireContext(), "New passwords do not match", Toast.LENGTH_SHORT).show();
            } else {
                callChangePasswordApi(currentPass, newPass, dialog, dialogProgressBar, btnUpdatePass);
            }
        });

        dialog.show();
    }

    private void callChangePasswordApi(String currentPassword, String newPassword, AlertDialog dialog, ProgressBar dialogProgressBar, Button btnUpdatePass) {
        dialogProgressBar.setVisibility(View.VISIBLE);
        btnUpdatePass.setEnabled(false);

        String token = tokenManager.getAuthToken();

        if (token == null) {
            Toast.makeText(requireContext(), "Authentication token not found. Please log in again.", Toast.LENGTH_SHORT).show();
            dialogProgressBar.setVisibility(View.GONE);
            btnUpdatePass.setEnabled(true);
            return;
        }

        ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
        ChangePasswordRequest request = new ChangePasswordRequest(currentPassword, newPassword);

        Call<Void> call = apiService.changePassword("Bearer " + token, request);

        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                dialogProgressBar.setVisibility(View.GONE);
                btnUpdatePass.setEnabled(true);

                if (response.isSuccessful()) {
                    Toast.makeText(requireContext(), "Password changed successfully! Please login again.", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    tokenManager.clearAuthToken();
                    Intent intent = new Intent(requireActivity(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    requireActivity().finish();
                } else if (response.code() == 401) {
                    Toast.makeText(requireContext(), "Incorrect current password.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(), "Failed to change password: " + response.message(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                dialogProgressBar.setVisibility(View.GONE);
                btnUpdatePass.setEnabled(true);
                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showChangeEmailDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.change_email_address_dialog, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();
        // Optional: Make dialog background transparent
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }


        TextView tvBackBtn = dialogView.findViewById(R.id.tvBackBtn);
        EditText etCurrentEmail = dialogView.findViewById(R.id.current_email);
        EditText etNewEmail = dialogView.findViewById(R.id.new_email);
        EditText etConfirmEmail = dialogView.findViewById(R.id.confirm_email);
        Button btnUpdateEmail = dialogView.findViewById(R.id.btnUpdateEmail);
        ProgressBar dialogProgressBar = dialogView.findViewById(R.id.progress_bar);

        etCurrentEmail.setText(currentUserEmail);

        tvBackBtn.setOnClickListener(v -> dialog.dismiss());

        btnUpdateEmail.setOnClickListener(v -> {
            String newEmail = etNewEmail.getText().toString();
            String confirmEmail = etConfirmEmail.getText().toString();
            String enteredCurrentEmail = etCurrentEmail.getText().toString();

            if (newEmail.isEmpty() || confirmEmail.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            } else if (!enteredCurrentEmail.equals(currentUserEmail)) {
                Toast.makeText(requireContext(), "Current email is incorrect", Toast.LENGTH_SHORT).show();
            } else if (!newEmail.equals(confirmEmail)) {
                Toast.makeText(requireContext(), "New emails do not match", Toast.LENGTH_SHORT).show();
            } else {
                callSendEmailOtpApi(enteredCurrentEmail, newEmail, dialog, dialogProgressBar, btnUpdateEmail);
            }
        });

        dialog.show();
    }

    private void callSendEmailOtpApi(String currentEmail, String newEmail, AlertDialog parentDialog, ProgressBar dialogProgressBar, Button btnUpdateEmail) {
        dialogProgressBar.setVisibility(View.VISIBLE);
        btnUpdateEmail.setEnabled(false);

        String token = tokenManager.getAuthToken();
        if (token == null) {
            Toast.makeText(requireContext(), "Authentication token not found. Please log in again.", Toast.LENGTH_SHORT).show();
            dialogProgressBar.setVisibility(View.GONE);
            btnUpdateEmail.setEnabled(true);
            return;
        }

        ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
        ChangeEmailRequest request = new ChangeEmailRequest(currentEmail, newEmail);

        Call<Void> call = apiService.sendEmailOtp("Bearer " + token, request);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                dialogProgressBar.setVisibility(View.GONE);
                btnUpdateEmail.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(requireContext(), "OTP sent to your new email!", Toast.LENGTH_SHORT).show();
                    parentDialog.dismiss();
                    showVerifyEmailOtpDialog(newEmail);
                } else if (response.code() == 409) {
                    Toast.makeText(requireContext(), "New email already exists.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(), "Failed to send OTP: " + response.message(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                dialogProgressBar.setVisibility(View.GONE);
                btnUpdateEmail.setEnabled(true);
                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showVerifyEmailOtpDialog(String newEmail) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.verify_email_dialog, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        // Optional: Make dialog background transparent
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }


        TextView tvBackBtn = dialogView.findViewById(R.id.tvBackBtn);
        EditText etOtp = dialogView.findViewById(R.id.et_otp);
        Button btnVerifyOtp = dialogView.findViewById(R.id.btn_verify_otp);
        TextView tvResendOtp = dialogView.findViewById(R.id.resend_otp);
        ProgressBar dialogProgressBar = dialogView.findViewById(R.id.progress_bar);

        startResendTimer(tvResendOtp, newEmail, dialogProgressBar);

        tvBackBtn.setOnClickListener(v -> dialog.dismiss());
        tvResendOtp.setOnClickListener(v -> {
            if (!v.isEnabled()) {
                Toast.makeText(requireContext(), "Please wait before resending.", Toast.LENGTH_SHORT).show();
                return;
            }
            resendEmailOtp(newEmail, dialogProgressBar, tvResendOtp);
        });

        btnVerifyOtp.setOnClickListener(v -> {
            String otp = etOtp.getText().toString();
            if (otp.isEmpty() || otp.length() != 6) {
                Toast.makeText(requireContext(), "Please enter a valid 6-digit OTP", Toast.LENGTH_SHORT).show();
            } else {
                callVerifyNewEmailApi(newEmail, otp, dialog, dialogProgressBar, btnVerifyOtp);
            }
        });

        dialog.show();
    }

    private void callVerifyNewEmailApi(String newEmail, String otp, AlertDialog dialog, ProgressBar dialogProgressBar, Button btnVerifyOtp) {
        dialogProgressBar.setVisibility(View.VISIBLE);
        btnVerifyOtp.setEnabled(false);

        String token = tokenManager.getAuthToken();
        if (token == null) {
            Toast.makeText(requireContext(), "Authentication token not found. Please log in again.", Toast.LENGTH_SHORT).show();
            dialogProgressBar.setVisibility(View.GONE);
            btnVerifyOtp.setEnabled(true);
            return;
        }

        ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
        VerifyNewEmailRequest request = new VerifyNewEmailRequest(newEmail, otp);

        Call<Void> call = apiService.verifyNewEmail("Bearer " + token, request);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                dialogProgressBar.setVisibility(View.GONE);
                btnVerifyOtp.setEnabled(true);

                if (response.isSuccessful()) {
                    Toast.makeText(requireContext(), "Email changed successfully! Please log in with your new email.", Toast.LENGTH_LONG).show();
                    dialog.dismiss();
                    tokenManager.clearAuthToken();
                    Intent intent = new Intent(requireActivity(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    requireActivity().finish();
                } else {
                    Toast.makeText(requireContext(), "Invalid OTP. Please try again.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                dialogProgressBar.setVisibility(View.GONE);
                btnVerifyOtp.setEnabled(true);
                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void resendEmailOtp(String newEmail, ProgressBar dialogProgressBar, TextView tvResendOtp) {
        dialogProgressBar.setVisibility(View.VISIBLE);
        tvResendOtp.setEnabled(false);

        String token = tokenManager.getAuthToken();
        String currentEmail = currentUserEmail;

        if (token == null || currentEmail == null) {
            Toast.makeText(requireContext(), "Authentication token or email not found.", Toast.LENGTH_SHORT).show();
            dialogProgressBar.setVisibility(View.GONE);
            tvResendOtp.setEnabled(true);
            return;
        }

        ApiService apiService = RetrofitClient.getRetrofitInstance().create(ApiService.class);
        ChangeEmailRequest request = new ChangeEmailRequest(currentEmail, newEmail);

        Call<Void> call = apiService.sendEmailOtp("Bearer " + token, request);
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                dialogProgressBar.setVisibility(View.GONE);
                if (response.isSuccessful()) {
                    Toast.makeText(requireContext(), "New OTP sent!", Toast.LENGTH_SHORT).show();
                    startResendTimer(tvResendOtp, newEmail, dialogProgressBar);
                } else {
                    Toast.makeText(requireContext(), "Failed to resend OTP.", Toast.LENGTH_SHORT).show();
                    tvResendOtp.setEnabled(true);
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                dialogProgressBar.setVisibility(View.GONE);
                tvResendOtp.setEnabled(true);
                Toast.makeText(requireContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startResendTimer(TextView tvResendOtp, String newEmail, ProgressBar dialogProgressBar) {
        tvResendOtp.setEnabled(false);
        tvResendOtp.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.darker_gray));
        new CountDownTimer(60000, 1000) {
            public void onTick(long millisUntilFinished) {
                tvResendOtp.setText("Resend OTP in " + (millisUntilFinished / 1000) + "s");
            }
            public void onFinish() {
                tvResendOtp.setEnabled(true);
                tvResendOtp.setTextColor(ContextCompat.getColor(requireContext(), R.color.app_link_blue));
                tvResendOtp.setText(R.string.didn_t_recieve_the_otp_resend);
            }
        }.start();
    }

    private void showLoading(boolean isLoading, ProgressBar progressBar) {
        if (progressBar != null) {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            // Also, disable other UI elements on the main fragment if needed
        }
    }
}