package com.chefai.app.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import java.util.Locale;

public final class AppSettings {

    private static final String PREFS = "app_settings";
    private static final String KEY_TIMER_ALERT = "timer_alert_enabled";
    private static final String KEY_MEAL_SUGGESTION = "meal_suggestion_enabled";
    private static final String KEY_LANGUAGE = "app_language";

    private AppSettings() {
    }

    public static boolean isTimerAlertEnabled(Context context) {
        return prefs(context).getBoolean(KEY_TIMER_ALERT, true);
    }

    public static void setTimerAlertEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_TIMER_ALERT, enabled).apply();
    }

    public static boolean isMealSuggestionEnabled(Context context) {
        return prefs(context).getBoolean(KEY_MEAL_SUGGESTION, true);
    }

    public static void setMealSuggestionEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_MEAL_SUGGESTION, enabled).apply();
    }

    public static String getLanguage(Context context) {
        return prefs(context).getString(KEY_LANGUAGE, "vi");
    }

    public static void setLanguage(Context context, String language) {
        prefs(context).edit().putString(KEY_LANGUAGE, language).apply();
        applyLanguage(context);
    }

    public static void applyLanguage(Context context) {
        String lang = getLanguage(context);
        Locale locale = new Locale(lang);
        Locale.setDefault(locale);

        Configuration config = new Configuration(context.getResources().getConfiguration());
        config.setLocale(locale);
        context.getResources().updateConfiguration(config, context.getResources().getDisplayMetrics());
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, 0);
    }
}
