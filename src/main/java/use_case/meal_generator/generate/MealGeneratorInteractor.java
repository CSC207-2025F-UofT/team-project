package use_case.meal_generator.generate;

import use_case.meal_generator.RecipeSearch;

import entity.FoodItem;
import use_case.meal_generator.generate.MealGeneratorOutputBoundary.RecipeFailureReason;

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
            outputBoundary.prepareRecipeFailure(RecipeFailureReason.INVALID_REQUEST);
            return;
        }

        List<String> foodIds = inputData.getFoodIds();
        if (foodIds == null || foodIds.isEmpty() || foodIds.stream().anyMatch(id -> id == null || id.isBlank())) {
            outputBoundary.prepareRecipeFailure(RecipeFailureReason.INVALID_INGREDIENT_SELECTION);
            return;
        }

        double target = inputData.getTargetCalories();
        if (!Double.isFinite(target) || target <= 0) {
            outputBoundary.prepareRecipeFailure(RecipeFailureReason.INVALID_TARGET);
            return;
        }

        List<FoodItem> ingredients = new ArrayList<>(foodIds.size());
        for (String foodId : foodIds) {
            FoodItem food = foodBank.getFoodById(foodId);
            if (food == null) {
                outputBoundary.prepareRecipeFailure(RecipeFailureReason.STALE_FOOD_SELECTION);
                return;
            }
            ingredients.add(food);
        }

        MealGeneratorOutputData result;
        try {
            result = recipeSearch.search(ingredients, target, inputData.getCuisine());
        } catch (IOException exception) {
            String message = exception.getMessage();
            outputBoundary.prepareRecipeFailure(RecipeFailureReason.SEARCH_FAILED);
            return;
        }
        outputBoundary.prepareRecipeView(result);
    }
}
