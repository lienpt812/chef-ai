package com.chefai.app.model;

import java.util.List;

public class Recipe {
    private long id;
    private String title;
    private String description;
    private List<Ingredient> ingredients;
    private List<CookingStep> steps;
    private int cookTime;
    private int prepTime;
    private int servings;
    private String difficulty; // Easy / Medium / Hard
    private String category;
    private boolean isFavorite;
    private boolean aiGenerated;
    private String createdAt;

    public static class Ingredient {
        public String name;
        public String amount;

        public Ingredient(String name, String amount) {
            this.name = name;
            this.amount = amount;
        }
    }

    public static class CookingStep {
        public int step;
        public String instruction;
        public int durationMinutes; // 0 if not specified

        public CookingStep(int step, String instruction, int durationMinutes) {
            this.step = step;
            this.instruction = instruction;
            this.durationMinutes = durationMinutes;
        }
    }

    // Constructors
    public Recipe() {}

    public Recipe(String title, String description, List<Ingredient> ingredients,
                  List<CookingStep> steps, int cookTime, int prepTime,
                  int servings, String difficulty, String category) {
        this.title = title;
        this.description = description;
        this.ingredients = ingredients;
        this.steps = steps;
        this.cookTime = cookTime;
        this.prepTime = prepTime;
        this.servings = servings;
        this.difficulty = difficulty;
        this.category = category;
        this.isFavorite = false;
        this.aiGenerated = false;
        this.createdAt = String.valueOf(System.currentTimeMillis());
    }

    // Getters & Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<Ingredient> getIngredients() { return ingredients; }
    public void setIngredients(List<Ingredient> ingredients) { this.ingredients = ingredients; }

    public List<CookingStep> getSteps() { return steps; }
    public void setSteps(List<CookingStep> steps) { this.steps = steps; }

    public int getCookTime() { return cookTime; }
    public void setCookTime(int cookTime) { this.cookTime = cookTime; }

    public int getPrepTime() { return prepTime; }
    public void setPrepTime(int prepTime) { this.prepTime = prepTime; }

    public int getTotalTime() { return cookTime + prepTime; }

    public int getServings() { return servings; }
    public void setServings(int servings) { this.servings = servings; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }

    public boolean isAiGenerated() { return aiGenerated; }
    public void setAiGenerated(boolean aiGenerated) { this.aiGenerated = aiGenerated; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
