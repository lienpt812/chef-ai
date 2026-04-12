package com.chefai.app.database;

import android.content.Context;

import androidx.room.Room;

import com.chefai.app.model.Recipe;

import java.util.ArrayList;
import java.util.List;

public class RecipeRepository {

    private static final String DATABASE_NAME = "chefai.db";
    private static volatile AppDatabase appDatabase;
    private final RecipeDao recipeDao;

    public RecipeRepository(Context context) {
        AppDatabase db = appDatabase;
        if (db == null) {
            synchronized (RecipeRepository.class) {
                db = appDatabase;
                if (db == null) {
                    db = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DATABASE_NAME)
                            .allowMainThreadQueries()
                            .build();
                    appDatabase = db;
                }
            }
        }
        recipeDao = db.recipeDao();

        if (recipeDao.countRecipes() == 0) {
            recipeDao.insertRecipes(createSampleRecipes());
        }
    }

    public long insertRecipe(Recipe recipe) {
        return recipeDao.insertRecipe(toEntity(recipe));
    }

    public List<Recipe> getAllRecipes() {
        return toRecipes(recipeDao.getAllRecipes());
    }

    public List<Recipe> getFavorites() {
        return toRecipes(recipeDao.getFavorites());
    }

    public Recipe getRecipe(long id) {
        RecipeEntity entity = recipeDao.getRecipe(id);
        return entity == null ? null : toRecipe(entity);
    }

    public void toggleFavorite(long id, boolean isFavorite) {
        recipeDao.toggleFavorite(id, isFavorite);
    }

    public void deleteRecipe(long id) {
        recipeDao.deleteRecipe(id);
    }

    public List<Recipe> searchRecipes(String query) {
        String like = "%" + query + "%";
        return toRecipes(recipeDao.searchRecipes(like));
    }

    public List<Recipe> getRecipesByCategory(String category) {
        return toRecipes(recipeDao.getRecipesByCategory(category));
    }

    private RecipeEntity toEntity(Recipe recipe) {
        RecipeEntity entity = new RecipeEntity();
        entity.id = recipe.getId();
        entity.title = recipe.getTitle();
        entity.description = recipe.getDescription();
        entity.ingredients = recipe.getIngredients();
        entity.steps = recipe.getSteps();
        entity.cookTime = recipe.getCookTime();
        entity.prepTime = recipe.getPrepTime();
        entity.servings = recipe.getServings();
        entity.difficulty = recipe.getDifficulty();
        entity.category = recipe.getCategory();
        entity.isFavorite = recipe.isFavorite();
        entity.aiGenerated = recipe.isAiGenerated();
        entity.createdAt = recipe.getCreatedAt() != null
                ? recipe.getCreatedAt()
                : String.valueOf(System.currentTimeMillis());
        return entity;
    }

    private Recipe toRecipe(RecipeEntity entity) {
        Recipe r = new Recipe();
        r.setId(entity.id);
        r.setTitle(entity.title);
        r.setDescription(entity.description);
        r.setIngredients(entity.ingredients);
        r.setSteps(entity.steps);
        r.setCookTime(entity.cookTime);
        r.setPrepTime(entity.prepTime);
        r.setServings(entity.servings);
        r.setDifficulty(entity.difficulty);
        r.setCategory(entity.category);
        r.setFavorite(entity.isFavorite);
        r.setAiGenerated(entity.aiGenerated);
        r.setCreatedAt(entity.createdAt);
        return r;
    }

    private List<Recipe> toRecipes(List<RecipeEntity> entities) {
        List<Recipe> recipes = new ArrayList<>();
        for (RecipeEntity entity : entities) {
            recipes.add(toRecipe(entity));
        }
        return recipes;
    }

    private List<RecipeEntity> createSampleRecipes() {
        List<RecipeEntity> samples = new ArrayList<>();
        long now = System.currentTimeMillis();

        Recipe carbonara = new Recipe();
        carbonara.setTitle("Mi y Carbonara");
        carbonara.setDescription("Mon mi kieu Rome voi thit xong khoi, trung va pho mai Pecorino");
        carbonara.setIngredients(sampleIngredientsCarbonara());
        carbonara.setSteps(sampleStepsCarbonara());
        carbonara.setCookTime(20);
        carbonara.setPrepTime(10);
        carbonara.setServings(4);
        carbonara.setDifficulty("Trung bình");
        carbonara.setCategory("Món Ý");
        carbonara.setFavorite(false);
        carbonara.setAiGenerated(false);
        carbonara.setCreatedAt(String.valueOf(now));
        samples.add(toEntity(carbonara));

        Recipe thaiCurry = new Recipe();
        thaiCurry.setTitle("Ca ri xanh Thai");
        thaiCurry.setDescription("Mon ca ri xanh Thai thom beo voi rau cu va dau hu");
        thaiCurry.setIngredients(sampleIngredientsThaiCurry());
        thaiCurry.setSteps(sampleStepsThaiCurry());
        thaiCurry.setCookTime(15);
        thaiCurry.setPrepTime(15);
        thaiCurry.setServings(4);
        thaiCurry.setDifficulty("Dễ");
        thaiCurry.setCategory("Món Á");
        thaiCurry.setFavorite(true);
        thaiCurry.setAiGenerated(false);
        thaiCurry.setCreatedAt(String.valueOf(now - 1000));
        samples.add(toEntity(thaiCurry));

        return samples;
    }

    private List<Recipe.Ingredient> sampleIngredientsCarbonara() {
        List<Recipe.Ingredient> list = new ArrayList<>();
        list.add(new Recipe.Ingredient("Mi spaghetti", "400g"));
        list.add(new Recipe.Ingredient("Pancetta", "150g"));
        list.add(new Recipe.Ingredient("Trung ga", "4 qua + 2 long do"));
        list.add(new Recipe.Ingredient("Pho mai Pecorino Romano", "100g"));
        list.add(new Recipe.Ingredient("Tieu den", "vua an"));
        return list;
    }

    private List<Recipe.CookingStep> sampleStepsCarbonara() {
        List<Recipe.CookingStep> list = new ArrayList<>();
        list.add(new Recipe.CookingStep(1, "Dun nuoc co muoi va luoc mi den khi vua toi", 10));
        list.add(new Recipe.CookingStep(2, "Ap chao pancetta den khi vang gion", 5));
        list.add(new Recipe.CookingStep(3, "Danh trung voi pho mai bao soi va tieu den", 2));
        list.add(new Recipe.CookingStep(4, "Tron mi nong voi pancetta, tat bep, them hon hop trung roi dao nhanh tay", 3));
        return list;
    }

    private List<Recipe.Ingredient> sampleIngredientsThaiCurry() {
        List<Recipe.Ingredient> list = new ArrayList<>();
        list.add(new Recipe.Ingredient("Sot ca ri xanh", "3 muong canh"));
        list.add(new Recipe.Ingredient("Nuoc cot dua", "400ml"));
        list.add(new Recipe.Ingredient("Dau hu", "300g"));
        list.add(new Recipe.Ingredient("Ot chuong", "2 qua"));
        list.add(new Recipe.Ingredient("Hung que Thai", "1 nam"));
        return list;
    }

    private List<Recipe.CookingStep> sampleStepsThaiCurry() {
        List<Recipe.CookingStep> list = new ArrayList<>();
        list.add(new Recipe.CookingStep(1, "Lam nong dau, xao sot ca ri xanh 2 phut", 2));
        list.add(new Recipe.CookingStep(2, "Them nuoc cot dua va dun nho lua", 3));
        list.add(new Recipe.CookingStep(3, "Them dau hu va rau cu, nau den khi mem", 8));
        list.add(new Recipe.CookingStep(4, "Niem nuoc mam, nuoc cot chanh va rai hung que", 2));
        return list;
    }
}
