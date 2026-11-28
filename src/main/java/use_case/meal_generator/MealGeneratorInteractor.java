package use_case.meal_generator;

import java.io.IOException;

public final class MealGeneratorInteractor implements MealGeneratorInputBoundary {
    private final MealGenerator generator;
    private final MealGeneratorOutputBoundary outputBoundary;
    private final RecipeSearchService recipeSearch;

    public MealGeneratorInteractor(MealGenerator generator,
                                   MealGeneratorOutputBoundary outputBoundary,
                                   RecipeSearchService recipeSearch) {
        this.generator = generator;
        this.outputBoundary = outputBoundary;
        this.recipeSearch = recipeSearch;
    }

    @Override
    public void searchRecipes(MealGeneratorInputData inputData, RecipeCuisine cuisine)
            throws IOException, InterruptedException {
        outputBoundary.prepareRecipeView(
                recipeSearch.search(inputData.getIngredients(), inputData.getTargetCalories(), cuisine));
    }

    @Override
    public void execute(MealGeneratorInputData inputData) {
        if (inputData == null) {
            outputBoundary.prepareFailView("Meal information is required.");
            return;
        }

        MealGenerator.GeneratedMeal meal;
        try {
            meal = generator.generate(inputData.getIngredients(), inputData.getTargetCalories());
        } catch (IllegalArgumentException exception) {
            outputBoundary.prepareFailView(exception.getMessage());
            return;
        }

        outputBoundary.prepareSuccessView(new MealGeneratorOutputData(
                meal.getPortions(),
                meal.getTotalNutrition().getCalories(),
                inputData.getTargetCalories()
        ));
    }
}
