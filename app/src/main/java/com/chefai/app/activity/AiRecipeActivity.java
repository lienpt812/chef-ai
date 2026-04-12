package com.chefai.app.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.chefai.app.R;
import com.chefai.app.database.RecipeRepository;
import com.chefai.app.model.Recipe;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.net.ConnectException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class AiRecipeActivity extends AppCompatActivity {

    private static final String[] BACKEND_URLS = {
            "http://10.0.2.2:3000/ai/recipes",
            "http://10.0.3.2:3000/ai/recipes",
            "http://localhost:3000/ai/recipes",
            "http://127.0.0.1:3000/ai/recipes"
    };

    private static final String[] DISH_SUGGESTIONS = {
            "Phở bò", "Bún chả", "Cháo gà", "Canh chua", "Bánh xèo", "Cá kho tộ"
    };

    private EditText etDishName;
    private LinearLayout llSuggestions;
    private ProgressBar progressBar;
    private CardView cardResult;
    private TextView tvResultTitle;
    private TextView tvResultMeta;
    private TextView tvResultSteps;
    private Button btnGenerate;
    private Button btnSaveRecipe;

    private final List<Recipe> generatedRecipes = new ArrayList<>();
    private RecipeRepository db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_recipe);

        db = new RecipeRepository(this);

        etDishName = findViewById(R.id.et_dish_name);
        llSuggestions = findViewById(R.id.ll_suggestions);
        progressBar = findViewById(R.id.progress_bar);
        cardResult = findViewById(R.id.card_result);
        tvResultTitle = findViewById(R.id.tv_result_title);
        tvResultMeta = findViewById(R.id.tv_result_meta);
        tvResultSteps = findViewById(R.id.tv_result_steps);
        btnGenerate = findViewById(R.id.btn_generate);
        btnSaveRecipe = findViewById(R.id.btn_save_recipe);
        ImageButton btnBack = findViewById(R.id.btn_back);

        btnBack.setOnClickListener(v -> finish());

        setupSuggestions();

        btnGenerate.setOnClickListener(v -> generateRecipeFromDishName());
        btnSaveRecipe.setOnClickListener(v -> saveRecipes());
    }

    private void setupSuggestions() {
        llSuggestions.removeAllViews();
        for (String dish : DISH_SUGGESTIONS) {
            Button chip = new Button(this);
            chip.setText(dish);
            chip.setTextSize(14f);
            chip.setBackgroundResource(R.drawable.bg_chip);
            chip.setTextColor(getResources().getColor(R.color.text_primary, null));

            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            p.setMarginEnd(10);
            chip.setLayoutParams(p);

            chip.setOnClickListener(v -> etDishName.setText(dish));
            llSuggestions.addView(chip);
        }
    }

    private void generateRecipeFromDishName() {
        String dishName = etDishName.getText().toString().trim();
        if (TextUtils.isEmpty(dishName)) {
            Toast.makeText(this, R.string.need_dish_name, Toast.LENGTH_SHORT).show();
            return;
        }

        btnGenerate.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        cardResult.setVisibility(View.GONE);
        generatedRecipes.clear();

        new Thread(() -> {
            try {
                JSONObject body = new JSONObject();
                body.put("dishName", dishName);
                body.put("count", 1);
                body.put("language", "vi");

                JSONObject response = requestBackend(body);
                List<Recipe> parsed = parseBackendResponse(response);
                if (parsed.isEmpty()) {
                    throw new IllegalStateException("No recipes returned");
                }

                generatedRecipes.addAll(parsed);
                Recipe first = generatedRecipes.get(0);

                runOnUiThread(() -> {
                    bindRecipeResult(first);
                    progressBar.setVisibility(View.GONE);
                    btnGenerate.setEnabled(true);
                    cardResult.setVisibility(View.VISIBLE);
                    Toast.makeText(this, getString(R.string.ai_result_count, generatedRecipes.size()), Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(View.GONE);
                    btnGenerate.setEnabled(true);
                    String message = formatBackendException(e);
                    if (TextUtils.isEmpty(message)) {
                        message = getString(R.string.ai_parse_error);
                    }
                    Toast.makeText(this, getString(R.string.ai_backend_error, message), Toast.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    private String readStreamAsString(InputStream stream) throws Exception {
        if (stream == null) return "";
        BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        return sb.toString();
    }

    private JSONObject parseResponseObject(String raw) throws Exception {
        String trimmed = raw == null ? "" : raw.trim();
        if (trimmed.startsWith("[")) {
            JSONObject wrapped = new JSONObject();
            wrapped.put("recipes", new JSONArray(trimmed));
            return wrapped;
        }
        return new JSONObject(trimmed);
    }

    private String extractBackendError(String raw) {
        try {
            JSONObject obj = new JSONObject(raw);
            String err = obj.optString("error", "");
            if (!TextUtils.isEmpty(err)) {
                return err;
            }
            if (obj.has("message")) {
                String msg = obj.optString("message", "");
                if (!TextUtils.isEmpty(msg)) return msg;
            }
        } catch (Exception ignored) {
            // Fall back to generic parse error string below.
        }
        return getString(R.string.ai_parse_error);
    }

    private String formatBackendException(Exception e) {
        String msg = e == null ? null : e.getMessage();
        Throwable cause = e == null ? null : e.getCause();

        boolean isConnectError = false;
        if (e instanceof ConnectException) {
            isConnectError = true;
        } else if (cause instanceof ConnectException) {
            isConnectError = true;
        } else if (!TextUtils.isEmpty(msg) && msg.toLowerCase().contains("connection refused")) {
            isConnectError = true;
        } else if (!TextUtils.isEmpty(msg) && msg.toLowerCase().contains("econnrefused")) {
            isConnectError = true;
        } else if (!TextUtils.isEmpty(msg) && msg.toLowerCase().contains("failed to connect")) {
            isConnectError = true;
        }

        if (isConnectError) {
            return getString(R.string.ai_connect_hint);
        }
        return msg;
    }

    private JSONObject requestBackend(JSONObject body) throws Exception {
        String lastError = null;

        for (String backendUrl : BACKEND_URLS) {
            HttpURLConnection conn = null;
            try {
                URL url = new URL(backendUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(30000);

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.toString().getBytes(StandardCharsets.UTF_8));
                }

                int code = conn.getResponseCode();
                String raw = readStreamAsString(code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream());
                if (code < 200 || code >= 300) {
                    // Backend responded; show this exact error instead of trying other fallback URLs.
                    throw new IllegalStateException(extractBackendError(raw));
                }
                return parseResponseObject(raw);
            } catch (Exception e) {
                if (e instanceof IllegalStateException) {
                    throw e;
                }
                lastError = e.getMessage();
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }

        if (TextUtils.isEmpty(lastError)) {
            lastError = getString(R.string.ai_parse_error);
        }
        throw new IllegalStateException(lastError);
    }

    private void bindRecipeResult(Recipe recipe) {
        tvResultTitle.setText(recipe.getTitle());

        String meta = "⏱ Thời gian: " + recipe.getTotalTime() + " phút\n"
                + "👥 Khẩu phần: " + recipe.getServings() + " người\n"
                + "📊 Độ khó: " + recipe.getDifficulty();
        tvResultMeta.setText(meta);

        StringBuilder steps = new StringBuilder();
        List<Recipe.CookingStep> list = recipe.getSteps();
        if (list != null) {
            int max = Math.min(4, list.size());
            for (int i = 0; i < max; i++) {
                Recipe.CookingStep step = list.get(i);
                steps.append(i + 1).append(". ").append(step.instruction).append("\n");
            }
        }
        tvResultSteps.setText(steps.toString().trim());
    }

    private List<Recipe> parseBackendResponse(JSONObject response) {
        List<Recipe> result = new ArrayList<>();
        JSONArray recipes = response.optJSONArray("recipes");
        if (recipes == null) {
            JSONObject data = response.optJSONObject("data");
            if (data != null) {
                recipes = data.optJSONArray("recipes");
            }
        }
        if (recipes == null) {
            return result;
        }

        for (int i = 0; i < recipes.length(); i++) {
            JSONObject item = recipes.optJSONObject(i);
            if (item == null) continue;

            List<Recipe.Ingredient> ingredients = new ArrayList<>();
            JSONArray ingArr = item.optJSONArray("ingredients");
            if (ingArr != null) {
                for (int j = 0; j < ingArr.length(); j++) {
                    JSONObject ing = ingArr.optJSONObject(j);
                    if (ing != null) {
                        ingredients.add(new Recipe.Ingredient(
                                ing.optString("name", "Nguyên liệu"),
                                ing.optString("amount", "")
                        ));
                    }
                }
            }

            List<Recipe.CookingStep> steps = new ArrayList<>();
            JSONArray stepArr = item.optJSONArray("steps");
            if (stepArr != null) {
                for (int j = 0; j < stepArr.length(); j++) {
                    JSONObject st = stepArr.optJSONObject(j);
                    if (st != null) {
                        steps.add(new Recipe.CookingStep(
                                st.optInt("step", j + 1),
                                st.optString("instruction", "Thực hiện bước nấu."),
                                st.optInt("durationMinutes", st.optInt("duration", 0))
                        ));
                    }
                }
            }

            Recipe recipe = new Recipe(
                    item.optString("title", "Công thức AI"),
                    item.optString("description", "Công thức do AI gợi ý"),
                    ingredients,
                    steps,
                    item.optInt("cookTime", 20),
                    item.optInt("prepTime", 10),
                    item.optInt("servings", 2),
                    item.optString("difficulty", "Trung bình"),
                    item.optString("category", "Món AI")
            );
            recipe.setAiGenerated(true);
            result.add(recipe);
        }

        return result;
    }

    private void saveRecipes() {
        if (generatedRecipes.isEmpty()) return;

        int savedCount = 0;
        for (Recipe recipe : generatedRecipes) {
            long id = db.insertRecipe(recipe);
            if (id != -1) {
                savedCount++;
            }
        }

        if (savedCount > 0) {
            Toast.makeText(this, getString(R.string.recipe_saved_count, savedCount), Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, R.string.save_failed, Toast.LENGTH_SHORT).show();
        }
    }
}
