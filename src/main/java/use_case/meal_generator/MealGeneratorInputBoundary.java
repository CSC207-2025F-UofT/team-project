package use_case.meal_generator;

import java.io.IOException;

public interface MealGeneratorInputBoundary {
    void execute(MealGeneratorInputData inputData);

    void searchRecipes(MealGeneratorInputData inputData, RecipeCuisine cuisine)
            throws IOException, InterruptedException;
}
