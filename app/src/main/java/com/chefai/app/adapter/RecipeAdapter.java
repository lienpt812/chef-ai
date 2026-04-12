package com.chefai.app.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.chefai.app.R;
import com.chefai.app.activity.RecipeDetailActivity;
import com.chefai.app.database.RecipeRepository;
import com.chefai.app.model.Recipe;

import java.util.List;
import java.util.Locale;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.ViewHolder> {

    private Context context;
    private List<Recipe> recipes;
    private RecipeRepository db;
    private OnRecipeActionListener listener;

    // ✅ MERGED constructor (fix)
    public RecipeAdapter(Context context, List<Recipe> recipes, RecipeRepository db, OnRecipeActionListener listener) {
        this.context = context;
        this.recipes = recipes;
        this.db = db;
        this.listener = listener;
    }

    public void updateData(List<Recipe> newList) {
        recipes.clear();
        recipes.addAll(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recipe_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Recipe recipe = recipes.get(position);

        holder.tvTitle.setText(recipe.getTitle());
        holder.tvDescription.setText(recipe.getDescription());
        holder.tvTime.setText(context.getString(R.string.total_time_format, recipe.getTotalTime()));
        holder.tvServings.setText(context.getString(R.string.servings_format, recipe.getServings()));
        holder.tvCategory.setText(context.getString(R.string.category_format, recipe.getCategory()));
        holder.tvDifficulty.setText(getDifficultyLabel(recipe.getDifficulty()));

        // ✅ Dropdown button
        holder.btnMore.setOnClickListener(v -> showPopupMenu(v, recipe));

        // Difficulty color
        int diffColor;
        switch (normalizeDifficulty(recipe.getDifficulty())) {
            case "easy":
                diffColor = R.color.difficulty_easy;
                break;
            case "hard":
                diffColor = R.color.difficulty_hard;
                break;
            default:
                diffColor = R.color.difficulty_medium;
        }
        holder.tvDifficulty.setTextColor(context.getResources().getColor(diffColor, null));

        // AI badge
        holder.tvAiBadge.setVisibility(recipe.isAiGenerated() ? View.VISIBLE : View.GONE);

        // Favorite
        holder.btnFavorite.setImageResource(recipe.isFavorite()
                ? android.R.drawable.btn_star_big_on
                : android.R.drawable.btn_star_big_off);

        holder.btnFavorite.setColorFilter(recipe.isFavorite()
                ? context.getResources().getColor(R.color.red, null)
                : context.getResources().getColor(R.color.text_secondary, null));

        holder.btnFavorite.setOnClickListener(v -> {
            boolean newFav = !recipe.isFavorite();
            recipe.setFavorite(newFav);
            db.toggleFavorite(recipe.getId(), newFav);
            notifyItemChanged(holder.getAdapterPosition());
        });

        // Click to detail
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, RecipeDetailActivity.class);
            intent.putExtra("recipe_id", recipe.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    private String getDifficultyLabel(String raw) {
        switch (normalizeDifficulty(raw)) {
            case "easy":
                return context.getString(R.string.difficulty_easy_vi);
            case "hard":
                return context.getString(R.string.difficulty_hard_vi);
            default:
                return context.getString(R.string.difficulty_medium_vi);
        }
    }

    private String normalizeDifficulty(String raw) {
        if (raw == null) return "medium";
        String d = raw.toLowerCase(Locale.ROOT);
        if (d.contains("easy") || d.contains("dễ") || d.contains("de")) return "easy";
        if (d.contains("hard") || d.contains("khó") || d.contains("kho")) return "hard";
        return "medium";
    }

    // ✅ Popup menu (clean, reused)
    private void showPopupMenu(View view, Recipe recipe) {
        PopupMenu popup = new PopupMenu(view.getContext(), view);
        popup.inflate(R.menu.menu_recipe_card);

        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_edit) {
                if (listener != null) listener.onEdit(recipe);
                return true;

            } else if (item.getItemId() == R.id.action_delete) {
                if (listener != null) listener.onDelete(recipe);
                return true;
            }
            return false;
        });

        popup.show();
    }

    // ✅ ViewHolder FIX (btnMore added correctly)
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvTime, tvServings, tvCategory, tvDifficulty, tvAiBadge;
        ImageButton btnFavorite, btnMore;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvDescription = itemView.findViewById(R.id.tv_description);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvServings = itemView.findViewById(R.id.tv_servings);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvDifficulty = itemView.findViewById(R.id.tv_difficulty);
            tvAiBadge = itemView.findViewById(R.id.tv_ai_badge);
            btnFavorite = itemView.findViewById(R.id.btn_favorite);
            btnMore = itemView.findViewById(R.id.btn_more); // ✅ FIX
        }
    }

    // ✅ Interface (unchanged logic)
    public interface OnRecipeActionListener {
        void onEdit(Recipe recipe);
        void onDelete(Recipe recipe);
    }
}