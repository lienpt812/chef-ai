package com.chefai.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.chefai.app.model.Recipe;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "chefai.db";
    private static final int DATABASE_VERSION = 1;

    // Table
    private static final String TABLE_RECIPES = "recipes";
    private static final String COL_ID = "id";
    private static final String COL_TITLE = "title";
    private static final String COL_DESCRIPTION = "description";
    private static final String COL_INGREDIENTS = "ingredients"; // JSON
    private static final String COL_STEPS = "steps"; // JSON
    private static final String COL_COOK_TIME = "cook_time";
    private static final String COL_PREP_TIME = "prep_time";
    private static final String COL_SERVINGS = "servings";
    private static final String COL_DIFFICULTY = "difficulty";
    private static final String COL_CATEGORY = "category";
    private static final String COL_IS_FAVORITE = "is_favorite";
    private static final String COL_AI_GENERATED = "ai_generated";
    private static final String COL_CREATED_AT = "created_at";

    private static final String CREATE_TABLE = "CREATE TABLE " + TABLE_RECIPES + " (" +
            COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_TITLE + " TEXT NOT NULL, " +
            COL_DESCRIPTION + " TEXT, " +
            COL_INGREDIENTS + " TEXT, " +
            COL_STEPS + " TEXT, " +
            COL_COOK_TIME + " INTEGER DEFAULT 0, " +
            COL_PREP_TIME + " INTEGER DEFAULT 0, " +
            COL_SERVINGS + " INTEGER DEFAULT 4, " +
            COL_DIFFICULTY + " TEXT DEFAULT 'Trung bình', " +
            COL_CATEGORY + " TEXT, " +
            COL_IS_FAVORITE + " INTEGER DEFAULT 0, " +
            COL_AI_GENERATED + " INTEGER DEFAULT 0, " +
            COL_CREATED_AT + " TEXT" +
            ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
        insertSampleRecipes(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECIPES);
        onCreate(db);
    }

    // ---- CRUD ----

    public long insertRecipe(Recipe recipe) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = recipeToValues(recipe);
        long id = db.insert(TABLE_RECIPES, null, cv);
        db.close();
        return id;
    }

    public List<Recipe> getAllRecipes() {
        List<Recipe> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_RECIPES, null, null, null, null, null,
                COL_CREATED_AT + " DESC");
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToRecipe(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public List<Recipe> getFavorites() {
        List<Recipe> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_RECIPES, null,
                COL_IS_FAVORITE + "=1", null, null, null, COL_CREATED_AT + " DESC");
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToRecipe(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public Recipe getRecipe(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_RECIPES, null,
                COL_ID + "=?", new String[]{String.valueOf(id)}, null, null, null);
        Recipe recipe = null;
        if (cursor.moveToFirst()) {
            recipe = cursorToRecipe(cursor);
        }
        cursor.close();
        db.close();
        return recipe;
    }

    public void toggleFavorite(long id, boolean isFavorite) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_IS_FAVORITE, isFavorite ? 1 : 0);
        db.update(TABLE_RECIPES, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void deleteRecipe(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_RECIPES, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public List<Recipe> searchRecipes(String query) {
        List<Recipe> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String like = "%" + query + "%";
        Cursor cursor = db.query(TABLE_RECIPES, null,
                COL_TITLE + " LIKE ? OR " + COL_CATEGORY + " LIKE ?",
                new String[]{like, like}, null, null, COL_CREATED_AT + " DESC");
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToRecipe(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public List<Recipe> getRecipesByCategory(String category) {
        List<Recipe> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_RECIPES, null,
                COL_CATEGORY + "=?", new String[]{category},
                null, null, COL_CREATED_AT + " DESC");
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToRecipe(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // ---- Helpers ----

    private ContentValues recipeToValues(Recipe recipe) {
        ContentValues cv = new ContentValues();
        cv.put(COL_TITLE, recipe.getTitle());
        cv.put(COL_DESCRIPTION, recipe.getDescription());
        cv.put(COL_INGREDIENTS, ingredientsToJson(recipe.getIngredients()));
        cv.put(COL_STEPS, stepsToJson(recipe.getSteps()));
        cv.put(COL_COOK_TIME, recipe.getCookTime());
        cv.put(COL_PREP_TIME, recipe.getPrepTime());
        cv.put(COL_SERVINGS, recipe.getServings());
        cv.put(COL_DIFFICULTY, recipe.getDifficulty());
        cv.put(COL_CATEGORY, recipe.getCategory());
        cv.put(COL_IS_FAVORITE, recipe.isFavorite() ? 1 : 0);
        cv.put(COL_AI_GENERATED, recipe.isAiGenerated() ? 1 : 0);
        cv.put(COL_CREATED_AT, recipe.getCreatedAt() != null
                ? recipe.getCreatedAt()
                : String.valueOf(System.currentTimeMillis()));
        return cv;
    }

    private Recipe cursorToRecipe(Cursor c) {
        Recipe r = new Recipe();
        r.setId(c.getLong(c.getColumnIndexOrThrow(COL_ID)));
        r.setTitle(c.getString(c.getColumnIndexOrThrow(COL_TITLE)));
        r.setDescription(c.getString(c.getColumnIndexOrThrow(COL_DESCRIPTION)));
        r.setIngredients(jsonToIngredients(c.getString(c.getColumnIndexOrThrow(COL_INGREDIENTS))));
        r.setSteps(jsonToSteps(c.getString(c.getColumnIndexOrThrow(COL_STEPS))));
        r.setCookTime(c.getInt(c.getColumnIndexOrThrow(COL_COOK_TIME)));
        r.setPrepTime(c.getInt(c.getColumnIndexOrThrow(COL_PREP_TIME)));
        r.setServings(c.getInt(c.getColumnIndexOrThrow(COL_SERVINGS)));
        r.setDifficulty(c.getString(c.getColumnIndexOrThrow(COL_DIFFICULTY)));
        r.setCategory(c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)));
        r.setFavorite(c.getInt(c.getColumnIndexOrThrow(COL_IS_FAVORITE)) == 1);
        r.setAiGenerated(c.getInt(c.getColumnIndexOrThrow(COL_AI_GENERATED)) == 1);
        r.setCreatedAt(c.getString(c.getColumnIndexOrThrow(COL_CREATED_AT)));
        return r;
    }

    private String ingredientsToJson(List<Recipe.Ingredient> list) {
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

    private List<Recipe.Ingredient> jsonToIngredients(String json) {
        List<Recipe.Ingredient> list = new ArrayList<>();
        if (json == null) return list;
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                list.add(new Recipe.Ingredient(obj.optString("name"), obj.optString("amount")));
            }
        } catch (JSONException ignored) {}
        return list;
    }

    private String stepsToJson(List<Recipe.CookingStep> list) {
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

    private List<Recipe.CookingStep> jsonToSteps(String json) {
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
        } catch (JSONException ignored) {}
        return list;
    }

    private void insertSampleRecipes(SQLiteDatabase db) {
        // Sample: Mi y Carbonara
        ContentValues cv1 = new ContentValues();
        cv1.put(COL_TITLE, "Mi y Carbonara");
        cv1.put(COL_DESCRIPTION, "Mon mi kieu Rome voi thit xong khoi, trung va pho mai Pecorino");
        cv1.put(COL_INGREDIENTS, "[{\"name\":\"Mi spaghetti\",\"amount\":\"400g\"},{\"name\":\"Pancetta\",\"amount\":\"150g\"},{\"name\":\"Trung ga\",\"amount\":\"4 qua + 2 long do\"},{\"name\":\"Pho mai Pecorino Romano\",\"amount\":\"100g\"},{\"name\":\"Tieu den\",\"amount\":\"vua an\"}]");
        cv1.put(COL_STEPS, "[{\"step\":1,\"instruction\":\"Dun nuoc co muoi va luoc mi den khi vua toi\",\"duration\":10},{\"step\":2,\"instruction\":\"Ap chao pancetta den khi vang gion\",\"duration\":5},{\"step\":3,\"instruction\":\"Danh trung voi pho mai bao soi va tieu den\",\"duration\":2},{\"step\":4,\"instruction\":\"Tron mi nong voi pancetta, tat bep, them hon hop trung roi dao nhanh tay\",\"duration\":3}]");
        cv1.put(COL_COOK_TIME, 20);
        cv1.put(COL_PREP_TIME, 10);
        cv1.put(COL_SERVINGS, 4);
        cv1.put(COL_DIFFICULTY, "Trung bình");
        cv1.put(COL_CATEGORY, "Món Ý");
        cv1.put(COL_IS_FAVORITE, 0);
        cv1.put(COL_AI_GENERATED, 0);
        cv1.put(COL_CREATED_AT, String.valueOf(System.currentTimeMillis()));
        db.insert(TABLE_RECIPES, null, cv1);

        // Sample: Ca ri xanh Thai
        ContentValues cv2 = new ContentValues();
        cv2.put(COL_TITLE, "Ca ri xanh Thai");
        cv2.put(COL_DESCRIPTION, "Mon ca ri xanh Thai thom beo voi rau cu va dau hu");
        cv2.put(COL_INGREDIENTS, "[{\"name\":\"Sot ca ri xanh\",\"amount\":\"3 muong canh\"},{\"name\":\"Nuoc cot dua\",\"amount\":\"400ml\"},{\"name\":\"Dau hu\",\"amount\":\"300g\"},{\"name\":\"Ot chuong\",\"amount\":\"2 qua\"},{\"name\":\"Hung que Thai\",\"amount\":\"1 nam\"}]");
        cv2.put(COL_STEPS, "[{\"step\":1,\"instruction\":\"Lam nong dau, xao sot ca ri xanh 2 phut\",\"duration\":2},{\"step\":2,\"instruction\":\"Them nuoc cot dua va dun nho lua\",\"duration\":3},{\"step\":3,\"instruction\":\"Them dau hu va rau cu, nau den khi mem\",\"duration\":8},{\"step\":4,\"instruction\":\"Niem nuoc mam, nuoc cot chanh va rai hung que\",\"duration\":2}]");
        cv2.put(COL_COOK_TIME, 15);
        cv2.put(COL_PREP_TIME, 15);
        cv2.put(COL_SERVINGS, 4);
        cv2.put(COL_DIFFICULTY, "Dễ");
        cv2.put(COL_CATEGORY, "Món Á");
        cv2.put(COL_IS_FAVORITE, 1);
        cv2.put(COL_AI_GENERATED, 0);
        cv2.put(COL_CREATED_AT, String.valueOf(System.currentTimeMillis() - 1000));
        db.insert(TABLE_RECIPES, null, cv2);
    }
}
