package com.chefai.app.database;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.chefai.app.model.Recipe;

import java.util.List;

@Entity(tableName = "recipes")
public class RecipeEntity {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    public long id;

    @ColumnInfo(name = "title")
    public String title;

    @ColumnInfo(name = "description")
    public String description;

    @ColumnInfo(name = "ingredients")
    public List<Recipe.Ingredient> ingredients;

    @ColumnInfo(name = "steps")
    public List<Recipe.CookingStep> steps;

    @ColumnInfo(name = "cook_time")
    public int cookTime;

    @ColumnInfo(name = "prep_time")
    public int prepTime;

    @ColumnInfo(name = "servings")
    public int servings;

    @ColumnInfo(name = "difficulty")
    public String difficulty;

    @ColumnInfo(name = "category")
    public String category;

    @ColumnInfo(name = "is_favorite")
    public boolean isFavorite;

    @ColumnInfo(name = "ai_generated")
    public boolean aiGenerated;

    @ColumnInfo(name = "created_at")
    public String createdAt;
}
