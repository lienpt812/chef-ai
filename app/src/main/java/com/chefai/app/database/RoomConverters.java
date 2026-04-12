package com.chefai.app.database;

import androidx.room.TypeConverter;

import com.chefai.app.model.Recipe;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class RoomConverters {

    @TypeConverter
    public String ingredientsToJson(List<Recipe.Ingredient> list) {
        if (list == null) return "[]";
        try {
            JSONArray arr = new JSONArray();
            for (Recipe.Ingredient ing : list) {
                JSONObject obj = new JSONObject();
                obj.put("name", ing.name);
                obj.put("amount", ing.amount);
                arr.put(obj);
            }
            return arr.toString();
        } catch (JSONException e) {
            return "[]";
        }
    }

    @TypeConverter
    public List<Recipe.Ingredient> jsonToIngredients(String json) {
        List<Recipe.Ingredient> list = new ArrayList<>();
        if (json == null) return list;
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                list.add(new Recipe.Ingredient(obj.optString("name"), obj.optString("amount")));
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    @TypeConverter
    public String stepsToJson(List<Recipe.CookingStep> list) {
        if (list == null) return "[]";
        try {
            JSONArray arr = new JSONArray();
            for (Recipe.CookingStep s : list) {
                JSONObject obj = new JSONObject();
                obj.put("step", s.step);
                obj.put("instruction", s.instruction);
                obj.put("duration", s.durationMinutes);
                arr.put(obj);
            }
            return arr.toString();
        } catch (JSONException e) {
            return "[]";
        }
    }

    @TypeConverter
    public List<Recipe.CookingStep> jsonToSteps(String json) {
        List<Recipe.CookingStep> list = new ArrayList<>();
        if (json == null) return list;
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                list.add(new Recipe.CookingStep(
                        obj.optInt("step", i + 1),
                        obj.optString("instruction"),
                        obj.optInt("duration", 0)
                ));
            }
        } catch (JSONException ignored) {
        }
        return list;
    }
}
