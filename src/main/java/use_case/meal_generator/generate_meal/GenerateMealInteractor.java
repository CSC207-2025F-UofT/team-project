package use_case.meal_generator.generate_meal;

import entity.FoodItem;
import entity.NutritionTotals;
import use_case.meal_generator.generate_meal.GenerateMealOutputBoundary.RecipeFailureReason;
import use_case.meal_generator.generate_meal.GenerateMealOutputData.Option;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishInputData.DishSnapshot;
import use_case.meal_generator.search_recipe.SearchRecipeInputBoundary;
import use_case.meal_generator.search_recipe.SearchRecipeInputData;
import use_case.meal_generator.search_recipe.SearchRecipeOutputBoundary;
import use_case.meal_generator.search_recipe.SearchRecipeOutputData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;

/** Loads ingredient choices, validates generation requests, and delegates recipe search. */
public final class GenerateMealInteractor implements GenerateMealInputBoundary {
    private final GenerateMealDataAccessInterface foodBank;
    private final GenerateMealOutputBoundary outputBoundary;
    private final SearchRecipeInputBoundary recipeSearch;

    public GenerateMealInteractor(GenerateMealDataAccessInterface foodBank,
                                  GenerateMealOutputBoundary outputBoundary,
                                  SearchRecipeInputBoundary recipeSearch) {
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

        recipeSearch.execute(new SearchRecipeInputData(ingredients, target, foodBank.getAllFoods()), new SearchRecipeOutputBoundary() {
            @Override
            public void prepareSuccessView(SearchRecipeOutputData result) {
                List<GenerateMealOutputData.Recipe> recipes = result.recipes.stream()
                        .map(GenerateMealInteractor::toGeneratedRecipe)
                        .collect(Collectors.toList());
                outputBoundary.prepareSuccessView(GenerateMealOutputData.forRecipes(recipes), isCurrent);
            }

            @Override
            public void prepareFailView(String errorMessage) {
                outputBoundary.prepareFailView(RecipeFailureReason.SEARCH_FAILED, isCurrent);
            }
        });
    }

    private static GenerateMealOutputData.Recipe toGeneratedRecipe(SearchRecipeOutputData.Recipe recipe) {
        List<GenerateMealOutputData.Row> rows = recipe.rows.stream()
                .map(GenerateMealInteractor::toGeneratedRow)
                .collect(Collectors.toList());

        SearchRecipeOutputData.MainIngredients main = recipe.mainIngredients;
        List<GenerateMealOutputData.Row> mainRows = main.rows.stream()
                .map(GenerateMealInteractor::toGeneratedRow)
                .collect(Collectors.toList());

        GenerateMealOutputData.MainIngredients mainIngredients =
                new GenerateMealOutputData.MainIngredients(
                        mainRows, main.grams, main.calories,
                        main.macros.protein, main.macros.carbs, main.macros.fat);

        String saveUnavailableReason = recipe.title == null || recipe.title.isBlank()
                ? "The recipe title is missing." : mainIngredients.saveUnavailableReason();
        DishSnapshot dishSnapshot = null;
        if (saveUnavailableReason.isEmpty()) {
            NutritionTotals nutrition = new NutritionTotals(mainIngredients.calories,
                    mainIngredients.protein, mainIngredients.carbs, mainIngredients.fat);
            dishSnapshot = new DishSnapshot(recipe.title, mainIngredients.grams, nutrition, recipe.newIngredients);
        }

        return new GenerateMealOutputData.Recipe(recipe.source,
                recipe.title == null ? "" : recipe.title,
                recipe.missingIngredientNames, rows, recipe.calories,
                recipe.instructions, mainIngredients, dishSnapshot, saveUnavailableReason);
    }

    private static GenerateMealOutputData.Row toGeneratedRow(SearchRecipeOutputData.Row row) {
        return new GenerateMealOutputData.Row(
                row.ingredient, row.grams, row.calories, row.originalMeasure,
                row.macros.protein, row.macros.carbs, row.macros.fat);
    }
}
