package interface_adapter.meal_generator;

import use_case.meal_generator.MealGeneratorInputBoundary;
import use_case.meal_generator.MealGeneratorInputData;
import use_case.meal_generator.RecipeCuisine;

import java.util.List;

public final class MealGeneratorController {
    private final MealGeneratorInputBoundary useCase;

    public MealGeneratorController(MealGeneratorInputBoundary useCase) {
        this.useCase = useCase;
    }

    public void loadIngredients() {
        useCase.loadIngredients();
    }

    public void searchRecipes(List<String> foodIds, double targetCalories, RecipeCuisine cuisine)
            throws InterruptedException {
        useCase.execute(new MealGeneratorInputData(foodIds, targetCalories, cuisine));
    }
}
