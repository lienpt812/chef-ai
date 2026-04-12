package com.chefai.app.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chefai.app.R;
import com.chefai.app.activity.RecipeDetailActivity;
import com.chefai.app.adapter.RecipeAdapter;
import com.chefai.app.database.RecipeRepository;
import com.chefai.app.model.Recipe;

import android.app.AlertDialog;
import android.content.Intent;

public class FavoritesFragment extends Fragment {

    private RecyclerView rvFavorites;
    private LinearLayout emptyState;
    private RecipeRepository db;
    private RecipeAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Reuse a simple layout - create fragment_favorites.xml similarly to fragment_home
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Hide search and categories for favorites
        view.findViewById(R.id.et_search).setVisibility(View.GONE);
        view.findViewById(R.id.category_container).setVisibility(View.GONE);
        view.findViewById(R.id.btn_ai_recipe).setVisibility(View.GONE);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = new RecipeRepository(requireContext());
        rvFavorites = view.findViewById(R.id.rv_recipes);
        rvFavorites.setLayoutManager(new LinearLayoutManager(getContext()));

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
        rvFavorites.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        adapter.updateData(db.getFavorites());
    }
}
