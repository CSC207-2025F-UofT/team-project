package use_case.meal_generator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class MealGeneratorInputData {
    private final List<String> foodIds;
    private final double targetCalories;
    private final RecipeCuisine cuisine;

    public MealGeneratorInputData(List<String> foodIds, double targetCalories, RecipeCuisine cuisine) {
        this.foodIds = foodIds == null ? null
                : Collections.unmodifiableList(new ArrayList<>(foodIds));
        this.targetCalories = targetCalories;
        this.cuisine = cuisine;
    }

    public List<String> getFoodIds() {
        return foodIds;
    }

    public double getTargetCalories() {
        return targetCalories;
    }

    public RecipeCuisine getCuisine() {
        return cuisine;
    }
}
