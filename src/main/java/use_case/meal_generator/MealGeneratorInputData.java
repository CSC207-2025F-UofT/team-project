package use_case.meal_generator;

import entity.FoodItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class MealGeneratorInputData {
    private final List<FoodItem> ingredients;
    private final double targetCalories;
    private final RecipeCuisine cuisine;

    public MealGeneratorInputData(List<FoodItem> ingredients, double targetCalories, RecipeCuisine cuisine) {
        this.ingredients = ingredients == null ? null
                : Collections.unmodifiableList(new ArrayList<>(ingredients));
        this.targetCalories = targetCalories;
        this.cuisine = cuisine;
    }

    public List<FoodItem> getIngredients() {
        return ingredients;
    }

    public double getTargetCalories() {
        return targetCalories;
    }

    public RecipeCuisine getCuisine() {
        return cuisine;
    }
}
