package com.prem.noticehubapp.util;

import android.content.Context;
import android.content.SharedPreferences;

public class TokenManager {

    private static final String PREF_NAME = "NoticeHubPref";
    private static final String KEY_AUTH_TOKEN = "token";
    // NEW: Add a key for the user's role
    private static final String KEY_USER_ROLE = "user_role";
    private final SharedPreferences prefs;

    public TokenManager(Context context) {
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Saves the JWT token to SharedPreferences.
     * @param token The JWT token to save.
     */
    public void saveAuthToken(String token) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_AUTH_TOKEN, token);
        editor.apply();
    }

    /**
     * Retrieves the JWT token from SharedPreferences.
     * @return The JWT token, or null if not found.
     */
    public String getAuthToken() {
        return prefs.getString(KEY_AUTH_TOKEN, null);
    }

    /**
     * Clears the JWT token from SharedPreferences.
     */
    public void clearAuthToken() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.remove(KEY_AUTH_TOKEN);
        editor.remove(KEY_USER_ROLE); // NEW: Also clear the role
        editor.apply();
    }

    /**
     * NEW: Saves the user's role to SharedPreferences.
     * @param role The user's role (e.g., "TEACHER", "STUDENT").
     */
    public void saveUserRole(String role) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_USER_ROLE, role);
        editor.apply();
    }

    /**
     * NEW: Retrieves the user's role from SharedPreferences.
     * @return The user's role, or null if not found.
     */
    public String getUserRole() {
        return prefs.getString(KEY_USER_ROLE, null);
    }
}