package interface_adapter.meal_generator;

import entity.FoodItem;
import use_case.meal_generator.MealGeneratorInputBoundary;
import use_case.meal_generator.MealGeneratorInputData;

import use_case.meal_generator.RecipeCuisine;

import java.io.IOException;
import java.util.List;

public final class MealGeneratorController {
    private final MealGeneratorInputBoundary useCase;

    public MealGeneratorController(MealGeneratorInputBoundary useCase) {
        this.useCase = useCase;
    }

    public void searchRecipes(List<FoodItem> ingredients, double targetCalories,
                              RecipeCuisine cuisine)
            throws IOException, InterruptedException {
        useCase.searchRecipes(new MealGeneratorInputData(ingredients, targetCalories), cuisine);
    }

    public void execute(List<FoodItem> ingredients, double targetCalories) {
        useCase.execute(new MealGeneratorInputData(ingredients, targetCalories));
    }
}
