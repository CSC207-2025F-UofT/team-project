package use_case.meal_generator.search_recipe;

import entity.FoodItem;

import java.util.List;

/** Holds resolved Food Bank items and the calorie target for a recipe search. */
public final class SearchRecipeInputData {
    private final List<FoodItem> foods;
    private final List<FoodItem> availableFoods;
    private final double targetCalories;

    public SearchRecipeInputData(List<FoodItem> foods, double targetCalories) {
        this(foods, targetCalories, foods);
    }

    public SearchRecipeInputData(List<FoodItem> foods, double targetCalories, List<FoodItem> availableFoods) {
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
