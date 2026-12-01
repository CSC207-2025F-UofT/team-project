package use_case.meal_generator.generate;

import use_case.meal_generator.RecipeSearch;

import entity.FoodItem;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** Loads ingredient choices, validates generation requests, and delegates recipe search. */
public final class MealGeneratorInteractor implements MealGeneratorInputBoundary {
    private final MealGeneratorDataAccessInterface foodBank;
    private final MealGeneratorOutputBoundary outputBoundary;
    private final RecipeSearch recipeSearch;

    public MealGeneratorInteractor(MealGeneratorDataAccessInterface foodBank,
                                   MealGeneratorOutputBoundary outputBoundary,
                                   RecipeSearch recipeSearch) {
        this.foodBank = foodBank;
        this.outputBoundary = outputBoundary;
        this.recipeSearch = recipeSearch;
    }

    @Override
    public void loadIngredients() {
        List<MealGeneratorOption> choices = foodBank.getAllFoods().stream()
                .sorted(Comparator.comparing(FoodItem::getName, String.CASE_INSENSITIVE_ORDER))
                .map(food -> new MealGeneratorOption(food.getId(), food.getName(),
                        food.getNutritionPer100g().getCalories()))
                .collect(Collectors.toList());
        outputBoundary.prepareIngredientChoices(new MealGeneratorOptionsOutputData(choices));
    }

    @Override
    public void execute(MealGeneratorInputData inputData) throws InterruptedException {
        if (inputData == null || inputData.getCuisine() == null) {
            outputBoundary.prepareRecipeFailure("Recipe search information is required.");
            return;
        }

        List<String> foodIds = inputData.getFoodIds();
        if (foodIds == null || foodIds.isEmpty() || foodIds.stream().anyMatch(id -> id == null || id.isBlank())) {
            outputBoundary.prepareRecipeFailure("Select at least one valid ingredient.");
            return;
        }

        double target = inputData.getTargetCalories();
        if (!Double.isFinite(target) || target <= 0) {
            outputBoundary.prepareRecipeFailure("Enter a positive, finite calorie target.");
            return;
        }

        List<FoodItem> ingredients = new ArrayList<>(foodIds.size());
        for (String foodId : foodIds) {
            FoodItem food = foodBank.getFoodById(foodId);
            if (food == null) {
                outputBoundary.prepareRecipeFailure("A selected ingredient is no longer in your Food Bank. "
                        + "Refresh the ingredient list and try again.");
                return;
            }
            ingredients.add(food);
        }

        MealGeneratorOutputData result;
        try {
            result = recipeSearch.search(ingredients, target, inputData.getCuisine());
        } catch (IOException exception) {
            String message = exception.getMessage();
            outputBoundary.prepareRecipeFailure(message == null || message.isBlank()
                    ? "Recipe search is temporarily unavailable." : message);
            return;
        }
        outputBoundary.prepareRecipeView(result);
    }
}
