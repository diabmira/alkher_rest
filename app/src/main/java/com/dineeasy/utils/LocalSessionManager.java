package com.dineeasy.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class LocalSessionManager {
    private static final String PREFS = "dineeasy_local_session";
    private static final String KEY_GUEST_MODE = "guest_mode";
    private static final String KEY_DEMO_ROLE = "demo_role";

    public static void setGuestMode(Context context, boolean enabled) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_GUEST_MODE, enabled).apply();
    }

    public static boolean isGuestMode(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_GUEST_MODE, false);
    }

    public static void setDemoRole(Context context, String role) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (role == null || role.trim().isEmpty()) {
            prefs.edit().remove(KEY_DEMO_ROLE).apply();
            return;
        }
        prefs.edit().putString(KEY_DEMO_ROLE, role.trim()).apply();
    }

    public static String getDemoRole(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return prefs.getString(KEY_DEMO_ROLE, "");
    }

    public static void clear(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }
}
