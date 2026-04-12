package com.chefai.app.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface RecipeDao {

    @Insert
    long insertRecipe(RecipeEntity recipe);

    @Insert
    void insertRecipes(List<RecipeEntity> recipes);

    @Update
    void updateRecipe(RecipeEntity recipe);

    @Query("SELECT * FROM recipes ORDER BY created_at DESC")
    List<RecipeEntity> getAllRecipes();

    @Query("SELECT * FROM recipes WHERE is_favorite = 1 ORDER BY created_at DESC")
    List<RecipeEntity> getFavorites();

    @Query("SELECT * FROM recipes WHERE id = :id LIMIT 1")
    RecipeEntity getRecipe(long id);

    @Query("UPDATE recipes SET is_favorite = :isFavorite WHERE id = :id")
    void toggleFavorite(long id, boolean isFavorite);

    @Query("DELETE FROM recipes WHERE id = :id")
    void deleteRecipe(long id);

    @Query("SELECT * FROM recipes WHERE title LIKE :like OR category LIKE :like ORDER BY created_at DESC")
    List<RecipeEntity> searchRecipes(String like);

    @Query("SELECT * FROM recipes WHERE category = :category ORDER BY created_at DESC")
    List<RecipeEntity> getRecipesByCategory(String category);

    @Query("SELECT COUNT(*) FROM recipes")
    int countRecipes();
}
