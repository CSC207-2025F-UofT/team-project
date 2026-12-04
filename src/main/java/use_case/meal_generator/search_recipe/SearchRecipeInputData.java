package use_case.meal_generator.search_recipe;

import entity.FoodItem;

import java.util.List;

/** Holds resolved Food Bank items and the calorie target for a recipe search. */
public final class SearchRecipeInputData {
    private final List<FoodItem> foods;
    private final double targetCalories;

    public SearchRecipeInputData(List<FoodItem> foods, double targetCalories) {
        this.foods = List.copyOf(foods);
        this.targetCalories = targetCalories;
    }

    public List<FoodItem> getFoods() {
        return foods;
    }

    public double getTargetCalories() {
        return targetCalories;
    }
}
