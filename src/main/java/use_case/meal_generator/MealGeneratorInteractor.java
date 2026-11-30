package use_case.meal_generator;

import entity.FoodItem;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class MealGeneratorInteractor implements MealGeneratorInputBoundary {
    private final MealGeneratorFoodDataAccessInterface foodBank;
    private final MealGeneratorOutputBoundary outputBoundary;
    private final RecipeSearchService recipeSearch;

    public MealGeneratorInteractor(MealGeneratorFoodDataAccessInterface foodBank,
                                   MealGeneratorOutputBoundary outputBoundary,
                                   RecipeSearchService recipeSearch) {
        this.foodBank = foodBank;
        this.outputBoundary = outputBoundary;
        this.recipeSearch = recipeSearch;
    }

    @Override
    public void loadIngredients() {
        List<FoodItem> foods = foodBank.getAllFoods().stream()
                .sorted(Comparator.comparing(FoodItem::getName, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
        outputBoundary.prepareIngredientChoices(foods);
    }

    @Override
    public void execute(MealGeneratorInputData inputData) throws InterruptedException {
        if (inputData == null || inputData.getCuisine() == null) {
            outputBoundary.prepareRecipeFailure("Recipe search information is required.");
            return;
        }

        List<FoodItem> ingredients = inputData.getIngredients();
        if (ingredients == null || ingredients.isEmpty() || ingredients.stream().anyMatch(Objects::isNull)) {
            outputBoundary.prepareRecipeFailure("Select at least one valid ingredient.");
            return;
        }

        double target = inputData.getTargetCalories();
        if (!Double.isFinite(target) || target <= 0) {
            outputBoundary.prepareRecipeFailure("Enter a positive, finite calorie target.");
            return;
        }

        RecipeSearchResult result;
        try {
            result = recipeSearch.search(ingredients, target, inputData.getCuisine());
        } catch (IOException exception) {
            outputBoundary.prepareRecipeFailure(exception.getMessage());
            return;
        }
        outputBoundary.prepareRecipeView(result);
    }
}
