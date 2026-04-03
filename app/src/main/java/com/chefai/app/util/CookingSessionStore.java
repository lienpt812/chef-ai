package com.chefai.app.util;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class CookingSessionStore {

    private static final String PREFS_NAME = "cooking_sessions_prefs";
    private static final String KEY_SESSIONS = "sessions_json";

    private CookingSessionStore() {
    }

    public static class Session {
        public long recipeId;
        public String recipeTitle;
        public int currentStep;
        public int totalSteps;
        public long updatedAt;
    }

    public static void upsertSession(Context context, long recipeId, String recipeTitle, int currentStep, int totalSteps) {
        List<Session> sessions = getSessions(context);
        Session existing = null;
        for (Session s : sessions) {
            if (s.recipeId == recipeId) {
                existing = s;
                break;
            }
        }
        if (existing == null) {
            existing = new Session();
            existing.recipeId = recipeId;
            sessions.add(existing);
        }
        existing.recipeTitle = recipeTitle;
        existing.currentStep = currentStep;
        existing.totalSteps = totalSteps;
        existing.updatedAt = System.currentTimeMillis();
        saveSessions(context, sessions);
    }

    public static Session getSession(Context context, long recipeId) {
        for (Session s : getSessions(context)) {
            if (s.recipeId == recipeId) {
                return s;
            }
        }
        return null;
    }

    public static void removeSession(Context context, long recipeId) {
        List<Session> sessions = getSessions(context);
        sessions.removeIf(s -> s.recipeId == recipeId);
        saveSessions(context, sessions);
    }

    public static List<Session> getSessions(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, 0);
        String json = prefs.getString(KEY_SESSIONS, "[]");
        List<Session> sessions = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                Session s = new Session();
                s.recipeId = obj.optLong("recipeId", -1);
                s.recipeTitle = obj.optString("recipeTitle", "");
                s.currentStep = obj.optInt("currentStep", 1);
                s.totalSteps = obj.optInt("totalSteps", 1);
                s.updatedAt = obj.optLong("updatedAt", 0L);
                if (s.recipeId != -1) {
                    sessions.add(s);
                }
            }
        } catch (Exception ignored) {
        }
        sessions.sort((a, b) -> Long.compare(b.updatedAt, a.updatedAt));
        return sessions;
    }

    private static void saveSessions(Context context, List<Session> sessions) {
        JSONArray arr = new JSONArray();
        try {
            for (Session s : sessions) {
                JSONObject obj = new JSONObject();
                obj.put("recipeId", s.recipeId);
                obj.put("recipeTitle", s.recipeTitle);
                obj.put("currentStep", s.currentStep);
                obj.put("totalSteps", s.totalSteps);
                obj.put("updatedAt", s.updatedAt);
                arr.put(obj);
            }
        } catch (Exception ignored) {
        }

        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, 0);
        prefs.edit().putString(KEY_SESSIONS, arr.toString()).apply();
    }
}
