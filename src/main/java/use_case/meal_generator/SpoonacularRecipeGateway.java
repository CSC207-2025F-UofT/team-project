package use_case.meal_generator;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.List;

public interface SpoonacularRecipeGateway {
    JsonArray findRecipes(List<String> ingredientNames, String cuisine)
            throws IOException, InterruptedException;

    JsonObject getRecipe(int recipeId) throws IOException, InterruptedException;

    double toGrams(String name, double amount, String unit)
            throws IOException, InterruptedException;

    JsonArray parseIngredientNutrition(List<String> ingredientLines)
            throws IOException, InterruptedException;
}
