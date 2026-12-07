package use_case.meal_generator.generate_meal.recipe_search;

import entity.FoodItem;

import java.util.List;

/** Holds resolved Food Bank items and the calorie target for a recipe search. */
public final class RecipeSearchInputData {
    private final List<FoodItem> foods;
    private final List<FoodItem> availableFoods;
    private final double targetCalories;

    public RecipeSearchInputData(List<FoodItem> foods, double targetCalories) {
        this(foods, targetCalories, foods);
    }

    public RecipeSearchInputData(List<FoodItem> foods, double targetCalories, List<FoodItem> availableFoods) {
        this.foods = List.copyOf(foods);
        this.availableFoods = List.copyOf(availableFoods);
        this.targetCalories = targetCalories;
    }

    public List<FoodItem> getFoods() {
        return foods;
    }

    public List<FoodItem> getAvailableFoods() {
        return availableFoods;
    }

    public double getTargetCalories() {
        return targetCalories;
    }
}
