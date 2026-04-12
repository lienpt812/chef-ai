package com.chefai.app.activity;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chefai.app.R;
import com.chefai.app.database.RecipeRepository;
import com.chefai.app.model.Recipe;

import java.util.Locale;

public class RecipeDetailActivity extends AppCompatActivity {

    private RecipeRepository db;
    private Recipe recipe;
    private ImageButton btnFavorite;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        db = new RecipeRepository(this);
        long recipeId = getIntent().getLongExtra("recipe_id", -1);
        if (recipeId == -1) { finish(); return; }

        recipe = db.getRecipe(recipeId);
        if (recipe == null) { finish(); return; }

        bindViews();
    }

    private void bindViews() {
        // Back
        ImageButton btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> onBackPressed());

        // Favorite
        btnFavorite = findViewById(R.id.btn_favorite);
        updateFavoriteIcon();
        btnFavorite.setOnClickListener(v -> {
            recipe.setFavorite(!recipe.isFavorite());
            db.toggleFavorite(recipe.getId(), recipe.isFavorite());
            updateFavoriteIcon();
        });

        // Delete
        ImageButton btnDelete = findViewById(R.id.btn_delete);
        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.delete_recipe_title)
                    .setMessage(getString(R.string.delete_recipe_message, recipe.getTitle()))
                    .setPositiveButton(R.string.delete, (d, w) -> {
                        db.deleteRecipe(recipe.getId());
                        Toast.makeText(this, R.string.recipe_deleted, Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        });

        // Title & description
        ((TextView) findViewById(R.id.tv_title)).setText(recipe.getTitle());
        ((TextView) findViewById(R.id.tv_description)).setText(recipe.getDescription());

        // Stats
        ((TextView) findViewById(R.id.tv_prep_time)).setText(getString(R.string.time_minutes, recipe.getPrepTime()));
        ((TextView) findViewById(R.id.tv_cook_time)).setText(getString(R.string.time_minutes, recipe.getCookTime()));
        ((TextView) findViewById(R.id.tv_servings)).setText(String.valueOf(recipe.getServings()));
        ((TextView) findViewById(R.id.tv_difficulty)).setText(getDifficultyLabel(recipe.getDifficulty()));

        // Ingredients RecyclerView (simple text list)
        RecyclerView rvIngredients = findViewById(R.id.rv_ingredients);
        rvIngredients.setLayoutManager(new LinearLayoutManager(this));
        rvIngredients.setAdapter(new IngredientAdapter(recipe.getIngredients()));

        // Steps RecyclerView
        RecyclerView rvSteps = findViewById(R.id.rv_steps);
        rvSteps.setLayoutManager(new LinearLayoutManager(this));
        rvSteps.setAdapter(new StepAdapter(recipe.getSteps()));

        // Start cooking mode
        findViewById(R.id.btn_start_cooking).setOnClickListener(v -> {
            Intent intent = new Intent(this, CookingModeActivity.class);
            intent.putExtra("recipe_id", recipe.getId());
            startActivity(intent);
        });
    }

    private void updateFavoriteIcon() {
        if (recipe.isFavorite()) {
            btnFavorite.setImageResource(android.R.drawable.btn_star_big_on);
            btnFavorite.setColorFilter(getResources().getColor(R.color.red, null));
        } else {
            btnFavorite.setImageResource(android.R.drawable.btn_star_big_off);
            btnFavorite.setColorFilter(getResources().getColor(R.color.text_secondary, null));
        }
    }

    private String getDifficultyLabel(String raw) {
        if (raw == null) return getString(R.string.difficulty_medium_vi);
        String d = raw.toLowerCase(Locale.ROOT);
        if (d.contains("easy") || d.contains("dễ") || d.contains("de")) {
            return getString(R.string.difficulty_easy_vi);
        }
        if (d.contains("hard") || d.contains("khó") || d.contains("kho")) {
            return getString(R.string.difficulty_hard_vi);
        }
        return getString(R.string.difficulty_medium_vi);
    }

    // ---- Inline adapters ----

    private static class IngredientAdapter
            extends RecyclerView.Adapter<IngredientAdapter.VH> {
        private java.util.List<Recipe.Ingredient> list;
        IngredientAdapter(java.util.List<Recipe.Ingredient> list) { this.list = list; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull android.view.ViewGroup parent, int viewType) {
            TextView tv = new TextView(parent.getContext());
            tv.setPadding(0, 10, 0, 10);
            tv.setTextSize(14f);
            tv.setTextColor(parent.getContext().getResources().getColor(R.color.text_primary, null));
            return new VH(tv);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Recipe.Ingredient ing = list.get(position);
            String text = ing.amount != null && !ing.amount.isEmpty()
                ? holder.itemView.getContext().getString(R.string.ingredient_with_amount, ing.name, ing.amount)
                : holder.itemView.getContext().getString(R.string.ingredient_without_amount, ing.name);
            ((TextView) holder.itemView).setText(text);
        }

        @Override public int getItemCount() { return list != null ? list.size() : 0; }
        static class VH extends RecyclerView.ViewHolder {
            VH(android.view.View v) { super(v); }
        }
    }

    private static class StepAdapter
            extends RecyclerView.Adapter<StepAdapter.VH> {
        private java.util.List<Recipe.CookingStep> list;
        StepAdapter(java.util.List<Recipe.CookingStep> list) { this.list = list; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull android.view.ViewGroup parent, int viewType) {
            TextView tv = new TextView(parent.getContext());
            tv.setPadding(0, 12, 0, 12);
            tv.setTextSize(14f);
            tv.setLineSpacing(4f, 1.2f);
            tv.setTextColor(parent.getContext().getResources().getColor(R.color.text_primary, null));
            return new VH(tv);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Recipe.CookingStep step = list.get(position);
            String text = step.durationMinutes > 0
                    ? holder.itemView.getContext().getString(
                    R.string.step_with_time,
                    step.step,
                    step.instruction,
                    step.durationMinutes)
                    : holder.itemView.getContext().getString(
                    R.string.step_without_time,
                    step.step,
                    step.instruction);
            ((TextView) holder.itemView).setText(text);
        }

        @Override public int getItemCount() { return list != null ? list.size() : 0; }
        static class VH extends RecyclerView.ViewHolder {
            VH(android.view.View v) { super(v); }
        }
    }
}
