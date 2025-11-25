package com.ankit.attendy.preference;



import android.content.Context;
import android.content.SharedPreferences;

/**
 * PrefsHelper - Singleton SharedPreferences utility
 * Handles session management + generic preference saving
 */
public class PrefsHelper {
    private static volatile PrefsHelper instance;
    private final SharedPreferences sharedPref;
    private static final String PREF_NAME = "attendy_prefs";

    // ------------------------------
    // Constructor (private)
    // ------------------------------
    private PrefsHelper(Context context) {
        sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // ------------------------------
    // Singleton instance
    // ------------------------------
    public static PrefsHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (PrefsHelper.class) {
                if (instance == null) {
                    instance = new PrefsHelper(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    // ------------------------------
    // Login/session management
    // ------------------------------
    public boolean isLoggedIn() {
        return getBoolean(PrefKeys.IS_LOGGED_IN, false);
    }

    public void setLoggedIn(boolean value) {
        saveBoolean(PrefKeys.IS_LOGGED_IN, value);
    }

    public String getAuthToken() {
        return getString(PrefKeys.AUTH_TOKEN, "");
    }

    public void setAuthToken(String value) {
        saveString(PrefKeys.AUTH_TOKEN, value != null ? value : "");
    }

    public String getUserId() {
        return getString(PrefKeys.USER_ID, "");
    }

    public void setUserId(String value) {
        saveString(PrefKeys.USER_ID, value != null ? value : "");
    }

    // ------------------------------
    // Generic save/get methods
    // ------------------------------
    public void saveString(String key, String value) {
        sharedPref.edit().putString(key, value).apply();
    }

    public String getString(String key, String defaultValue) {
        return sharedPref.getString(key, defaultValue);
    }

    public void saveInt(String key, int value) {
        sharedPref.edit().putInt(key, value).apply();
    }

    public int getInt(String key, int defaultValue) {
        return sharedPref.getInt(key, defaultValue);
    }

    public void saveBoolean(String key, boolean value) {
        sharedPref.edit().putBoolean(key, value).apply();
    }

    public boolean getBoolean(String key, boolean defaultValue) {
        return sharedPref.getBoolean(key, defaultValue);
    }

    public void saveLong(String key, long value) {
        sharedPref.edit().putLong(key, value).apply();
    }

    public long getLong(String key, long defaultValue) {
        return sharedPref.getLong(key, defaultValue);
    }

    public void saveFloat(String key, float value) {
        sharedPref.edit().putFloat(key, value).apply();
    }

    public float getFloat(String key, float defaultValue) {
        return sharedPref.getFloat(key, defaultValue);
    }

    // ------------------------------
    // Language preference helpers
    // ------------------------------
    public void setValue(String key, String value) {
        saveString(key, value);
    }

    public String getValue(String key, String defaultValue) {
        return getString(key, defaultValue);
    }

    // ------------------------------
    // Remove / Clear
    // ------------------------------
    public void remove(String key) {
        sharedPref.edit().remove(key).apply();
    }

    public void clearSession() {
        SharedPreferences.Editor editor = sharedPref.edit();
        editor.remove(PrefKeys.IS_LOGGED_IN);
        editor.remove(PrefKeys.AUTH_TOKEN);
        editor.remove(PrefKeys.USER_ID);
        editor.apply();
    }

    public void clearAll() {
        sharedPref.edit().clear().apply();
    }

    // ------------------------------
    // Keys
    // ------------------------------
    private static class PrefKeys {
        static final String IS_LOGGED_IN = "is_logged_in";
        static final String AUTH_TOKEN = "auth_token";
        static final String USER_ID = "user_id";
    }
}
