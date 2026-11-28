package use_case.meal_generator;

import com.google.gson.JsonObject;
import entity.FoodItem;
import entity.NutritionTotals;
import interface_adapter.meal_generator.MealGeneratorController;
import interface_adapter.meal_generator.MealGeneratorPresenter;
import interface_adapter.meal_generator.MealGeneratorViewModel;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecipeSearchFlowTest {
    private final MealGeneratorViewModel viewModel = new MealGeneratorViewModel();

    @Test
    void sendsCuisineAndShowsMissingIngredientsWithScaledRecipe() throws Exception {
        MealGeneratorController controller = controllerWith((terms, areas) -> {
            assertEquals(List.of("salmon"), terms);
            assertEquals(List.of("Japanese"), areas);
            JsonObject meal = salmonRecipe();
            meal.addProperty("strIngredient2", "Olive Oil");
            meal.addProperty("strMeasure2", "10 g");
            return List.of(meal);
        });

        controller.searchRecipes(List.of(salmon()), 200, RecipeCuisine.JAPANESE);

        RecipeSearchResult result = viewModel.getRecipeResult();
        assertEquals("Grilled Salmon", result.title);
        assertTrue(result.missingIngredients);
        assertEquals(List.of("Olive Oil"), result.missingIngredientNames);
        assertEquals(200, result.calories, 0.001);
        assertEquals(100, result.rows.get(0).grams, 0.001);
        assertEquals(5, result.rows.get(1).grams, 0.001);
    }

    @Test
    void omitsMissingWarningWhenAllIngredientsAreSelected() throws Exception {
        MealGeneratorController controller = controllerWith((terms, areas) ->
                List.of(salmonRecipe()));

        controller.searchRecipes(List.of(salmon()), 200, RecipeCuisine.ANY);

        RecipeSearchResult result = viewModel.getRecipeResult();
        assertFalse(result.missingIngredients);
        assertTrue(result.missingIngredientNames.isEmpty());
        assertEquals(200, result.calories, 0.001);
    }

    private MealGeneratorController controllerWith(TheMealDbRecipeGateway recipes) {
        RecipeSearchService search = new RecipeSearchService(null, recipes, null);
        MealGeneratorPresenter presenter = new MealGeneratorPresenter(viewModel);
        return new MealGeneratorController(new MealGeneratorInteractor(new MealGenerator(),
                presenter, search));
    }

    private static FoodItem salmon() {
        return new FoodItem("salmon", "Salmon", new NutritionTotals(200, 20, 0, 10));
    }

    private static JsonObject salmonRecipe() {
        JsonObject recipe = new JsonObject();
        recipe.addProperty("strMeal", "Grilled Salmon");
        recipe.addProperty("strIngredient1", "Salmon");
        recipe.addProperty("strMeasure1", "200 g");
        return recipe;
    }
}
