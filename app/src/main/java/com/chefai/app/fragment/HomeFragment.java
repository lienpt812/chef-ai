package com.chefai.app.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.app.AlertDialog;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chefai.app.R;
import com.chefai.app.activity.AiRecipeActivity;
import com.chefai.app.activity.RecipeDetailActivity;
import com.chefai.app.adapter.RecipeAdapter;
import com.chefai.app.database.RecipeRepository;
import com.chefai.app.model.Recipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class HomeFragment extends Fragment {

    private static final String[] CATEGORY_KEYS = {
        "ALL", "Italian", "Asian", "Breakfast", "Salad", "Dessert", "Soup"
    };
    private static final int[] CATEGORY_LABELS = {
        R.string.cat_all,
        R.string.cat_italian,
        R.string.cat_asian,
        R.string.cat_breakfast,
        R.string.cat_salad,
        R.string.cat_dessert,
        R.string.cat_soup
    };

    private RecyclerView rvRecipes;
    private EditText etSearch;
    private LinearLayout categoryContainer;
    private RecipeAdapter adapter;
    private RecipeRepository db;
    private String selectedCategory = "ALL";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = new RecipeRepository(requireContext());

        rvRecipes = view.findViewById(R.id.rv_recipes);
        etSearch = view.findViewById(R.id.et_search);
        categoryContainer = view.findViewById(R.id.category_container);
        Button btnAi = view.findViewById(R.id.btn_ai_recipe);

        // Setup RecyclerView
        rvRecipes.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RecipeAdapter(
                getContext(),
                db.getAllRecipes(),
                db,
                new RecipeAdapter.OnRecipeActionListener() {

                    @Override
                    public void onEdit(Recipe recipe) {
                        // 👉 Open editor (use your existing Activity if you have one)
                        Intent intent = new Intent(getContext(), RecipeDetailActivity.class);
                        intent.putExtra("recipe_id", recipe.getId());
                        startActivity(intent);
                    }

                    @Override
                    public void onDelete(Recipe recipe) {
                        new AlertDialog.Builder(getContext())
                                .setTitle("Delete")
                                .setMessage("Xoá thật nhá?")
                                .setPositiveButton("Delete", (d, w) -> {
                                    db.deleteRecipe(recipe.getId());

                                    // refresh list
                                    adapter.updateData(db.getAllRecipes());
                                })
                                .setNegativeButton("Cancel", null)
                                .show();
                    }
                }
        );
        rvRecipes.setAdapter(adapter);

        // Setup category chips
        setupCategories();

        // Search
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterRecipes(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // AI button
        btnAi.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), AiRecipeActivity.class));
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh when returning from AI recipe activity
        filterRecipes(etSearch.getText().toString());
    }

    private void setupCategories() {
        categoryContainer.removeAllViews();
        for (int i = 0; i < CATEGORY_KEYS.length; i++) {
            String cat = CATEGORY_KEYS[i];
            Button chip = new Button(getContext());
            chip.setText(getString(CATEGORY_LABELS[i]));
            chip.setTag(cat);
            chip.setTextSize(13f);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMarginEnd(8);
            chip.setLayoutParams(params);

            updateChipStyle(chip, cat.equals(selectedCategory));

            chip.setOnClickListener(v -> {
                selectedCategory = cat;
                // Update all chips style
                for (int j = 0; j < categoryContainer.getChildCount(); j++) {
                    Button c = (Button) categoryContainer.getChildAt(j);
                    updateChipStyle(c, selectedCategory.equals(c.getTag()));
                }
                filterRecipes(etSearch.getText().toString());
            });

            categoryContainer.addView(chip);
        }
    }

    private void updateChipStyle(Button chip, boolean selected) {
        if (selected) {
            chip.setBackgroundResource(R.drawable.bg_chip_selected);
            chip.setTextColor(getResources().getColor(R.color.white, null));
        } else {
            chip.setBackgroundResource(R.drawable.bg_chip);
            chip.setTextColor(getResources().getColor(R.color.text_secondary, null));
        }
    }

    private void filterRecipes(String query) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Recipe> source = db.getAllRecipes();
        List<Recipe> result = new ArrayList<>();
        for (Recipe recipe : source) {
            boolean matchCategory = matchesCategory(recipe.getCategory(), selectedCategory);
            boolean matchText = normalizedQuery.isEmpty()
                    || containsIgnoreCase(recipe.getTitle(), normalizedQuery)
                    || containsIgnoreCase(recipe.getCategory(), normalizedQuery);
            if (matchCategory && matchText) {
                result.add(recipe);
            }
        }
        adapter.updateData(result);
    }

    private boolean containsIgnoreCase(String text, String query) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(query);
    }

    private boolean matchesCategory(String recipeCategory, String selectedKey) {
        if ("ALL".equals(selectedKey)) {
            return true;
        }
        String c = recipeCategory == null ? "" : recipeCategory.toLowerCase(Locale.ROOT);
        switch (selectedKey) {
            case "Italian":
                return c.contains("ital") || c.contains("món ý") || c.contains("mon y");
            case "Asian":
                return c.contains("asian") || c.contains("món á") || c.contains("mon a") || c.contains("thái") || c.contains("thai");
            case "Breakfast":
                return c.contains("breakfast") || c.contains("bữa sáng") || c.contains("bua sang");
            case "Salad":
                return c.contains("salad");
            case "Dessert":
                return c.contains("dessert") || c.contains("tráng miệng") || c.contains("trang mieng");
            case "Soup":
                return c.contains("soup") || c.contains("súp") || c.contains("sup");
            default:
                return true;
        }
    }

    public interface RecipeActionListener {
        void onEdit(Recipe recipe);
        void onDelete(Recipe recipe);
    }


}
