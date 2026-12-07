package use_case.meal_generator.generate_meal;

import entity.FoodItem;
import entity.NutritionTotals;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;
import use_case.meal_generator.generate_meal.GenerateMealInputData.IngredientCorrection;
import use_case.meal_generator.generate_meal.GenerateMealOutputBoundary.RecipeFailureReason;
import use_case.meal_generator.generate_meal.GenerateMealOutputData.GeneratedDish;
import use_case.meal_generator.generate_meal.GenerateMealOutputData.Option;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchInputData;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchInterface;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchOutputData;

/** Loads ingredient choices, validates generation requests, and delegates recipe search. */
public final class GenerateMealInteractor implements GenerateMealInputBoundary {
    private final GenerateMealDataAccessInterface foodBank;
    private final GenerateMealOutputBoundary outputBoundary;
    private final RecipeSearchInterface recipeSearch;

    public GenerateMealInteractor(GenerateMealDataAccessInterface foodBank,
                                  GenerateMealOutputBoundary outputBoundary,
                                  RecipeSearchInterface recipeSearch) {
        this.foodBank = foodBank;
        this.outputBoundary = outputBoundary;
        this.recipeSearch = recipeSearch;
    }

    @Override
    public void loadIngredients() {
        List<Option> choices = foodBank.getAllFoods().stream()
                .sorted(Comparator.comparing(FoodItem::getName, String.CASE_INSENSITIVE_ORDER))
                .map(food -> new Option(food.getId(), food.getName(),
                        food.getNutritionPer100g().getCalories()))
                .collect(Collectors.toList());
        outputBoundary.prepareIngredientChoices(new GenerateMealOutputData.IngredientChoices(choices));
    }

    @Override
    public void execute(GenerateMealInputData inputData, BooleanSupplier isCurrent) throws InterruptedException {
        if (inputData == null) {
            outputBoundary.prepareFailView(RecipeFailureReason.INVALID_REQUEST, isCurrent);
            return;
        }

        List<String> foodIds = inputData.getFoodIds();
        if (foodIds == null || foodIds.isEmpty() || foodIds.stream().anyMatch(id -> id == null || id.isBlank())) {
            outputBoundary.prepareFailView(RecipeFailureReason.INVALID_INGREDIENT_SELECTION, isCurrent);
            return;
        }

        double target = inputData.getTargetCalories();
        if (!Double.isFinite(target) || target <= 0) {
            outputBoundary.prepareFailView(RecipeFailureReason.INVALID_TARGET, isCurrent);
            return;
        }

        List<FoodItem> ingredients = new ArrayList<>(foodIds.size());
        for (String foodId : foodIds) {
            FoodItem food = foodBank.getFoodById(foodId);
            if (food == null) {
                outputBoundary.prepareFailView(RecipeFailureReason.STALE_FOOD_SELECTION, isCurrent);
                return;
            }
            ingredients.add(food);
        }

        RecipeSearchInputData request = new RecipeSearchInputData(ingredients, target, foodBank.getAllFoods());
        RecipeSearchOutputData result;
        try {
            result = recipeSearch.search(request);
        } catch (IOException exception) {
            outputBoundary.prepareFailView(RecipeFailureReason.SEARCH_FAILED, isCurrent);
            return;
        }
        List<GenerateMealOutputData.Recipe> recipes = result.recipes.stream()
                .map(GenerateMealInteractor::toGeneratedRecipe)
                .collect(Collectors.toList());
        outputBoundary.prepareSuccessView(GenerateMealOutputData.forRecipes(recipes), isCurrent);
    }

    @Override
    public void correctIngredient(IngredientCorrection correction) {
        GenerateMealOutputData.Recipe recipe;
        try {
            recipe = toGeneratedRecipe(correction.recipe.correct(correction.ingredientIndex,
                    optionalNumber(correction.grams), optionalNumber(correction.calories),
                    optionalNumber(correction.protein), optionalNumber(correction.carbs), optionalNumber(correction.fat)));
        } catch (IllegalArgumentException exception) {
            outputBoundary.prepareIngredientCorrection(correction.recipeIndex, correction.recipe, null,
                    "Enter a positive weight and nonnegative nutrition values, or leave unknown fields blank.");
            return;
        }
        outputBoundary.prepareIngredientCorrection(correction.recipeIndex, correction.recipe, recipe, "");
    }

    private static Double optionalNumber(String text) {
        return text.isBlank() ? null : Double.valueOf(text.strip());
    }

    private static GenerateMealOutputData.Recipe toGeneratedRecipe(RecipeSearchOutputData.Recipe recipe) {
        List<GenerateMealOutputData.Row> rows = recipe.rows.stream()
                .map(GenerateMealInteractor::toGeneratedRow)
                .collect(Collectors.toList());

        GenerateMealOutputData.MainIngredients mainIngredients = toTotals(recipe.mainIngredients);
        String saveUnavailableReason = resultSaveUnavailableReason(recipe, mainIngredients);
        GeneratedDish generatedDish = null;
        if (saveUnavailableReason.isEmpty()) {
            NutritionTotals nutrition = new NutritionTotals(mainIngredients.calories,
                    mainIngredients.protein, mainIngredients.carbs, mainIngredients.fat);
            generatedDish = new GeneratedDish(recipe.title, mainIngredients.grams, nutrition);
        }

        return new GenerateMealOutputData.Recipe(recipe.source,
                recipe.title == null ? "" : recipe.title,
                recipe.missingIngredientNames, rows, recipe.calories,
                recipe.instructions, mainIngredients, generatedDish, saveUnavailableReason,
                recipe.original == null ? null : toTotals(recipe.original), recipe.nutrition);
    }

    private static String resultSaveUnavailableReason(RecipeSearchOutputData.Recipe recipe,
                                                      GenerateMealOutputData.MainIngredients totals) {
        if (recipe.title == null || recipe.title.isBlank()) {
            return "The recipe title is missing.";
        }
        if (recipe.nutrition != null) {
            if (recipe.calories == null) {
                return "A calorie-adjusted serving is required to save this dish.";
            }
            if (!recipe.mainIngredients.macros.isComplete()) {
                return "Complete ingredient nutrition is required to save this dish.";
            }
        }
        String incomplete = totals.saveUnavailableReason();
        return incomplete.isEmpty() && recipe.calories == null
                ? "A calorie-adjusted serving is required to save this dish." : incomplete;
    }

    private static GenerateMealOutputData.MainIngredients toTotals(RecipeSearchOutputData.MainIngredients totals) {
        return new GenerateMealOutputData.MainIngredients(
                totals.rows.stream().map(GenerateMealInteractor::toGeneratedRow).collect(Collectors.toList()),
                totals.grams, totals.calories, totals.macros.protein, totals.macros.carbs, totals.macros.fat);
    }

    private static GenerateMealOutputData.Row toGeneratedRow(RecipeSearchOutputData.Row row) {
        return new GenerateMealOutputData.Row(
                row.ingredient, row.grams, row.calories, row.originalMeasure,
                row.macros.protein, row.macros.carbs, row.macros.fat);
    }
}
