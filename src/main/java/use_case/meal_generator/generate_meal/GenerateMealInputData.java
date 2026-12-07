package use_case.meal_generator.generate_meal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import use_case.meal_generator.generate_meal.recipe_search.RecipeNutrition;

/** Carries the selected food IDs and calorie target for one request. */
public final class GenerateMealInputData {
    private final List<String> foodIds;
    private final double targetCalories;

    public GenerateMealInputData(List<String> foodIds, double targetCalories) {
        this.foodIds = foodIds == null ? null
                : Collections.unmodifiableList(new ArrayList<>(foodIds));
        this.targetCalories = targetCalories;
    }

    public List<String> getFoodIds() {
        return foodIds;
    }

    public double getTargetCalories() {
        return targetCalories;
    }

    /** Updates one original ingredient in the recipe currently displayed. */
    public static final class IngredientCorrection {
        final int recipeIndex;
        final RecipeNutrition recipe;
        final int ingredientIndex;
        final String grams;
        final String calories;
        final String protein;
        final String carbs;
        final String fat;

        public IngredientCorrection(int recipeIndex, RecipeNutrition recipe, int ingredientIndex,
                                    String grams, String calories, String protein, String carbs, String fat) {
            this.recipeIndex = recipeIndex;
            this.recipe = recipe;
            this.ingredientIndex = ingredientIndex;
            this.grams = grams;
            this.calories = calories;
            this.protein = protein;
            this.carbs = carbs;
            this.fat = fat;
        }
    }
}
