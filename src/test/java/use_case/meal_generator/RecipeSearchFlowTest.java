package use_case.meal_generator;

import entity.FoodItem;
import entity.NutritionTotals;
import interface_adapter.meal_generator.MealGeneratorController;
import interface_adapter.meal_generator.MealGeneratorPresenter;
import interface_adapter.meal_generator.MealGeneratorViewModel;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecipeSearchFlowTest {
    private final MealGeneratorViewModel viewModel = new MealGeneratorViewModel();

    @Test
    void sendsCuisineAndShowsMissingIngredientsWithScaledRecipe() throws Exception {
        MealGeneratorController controller = controllerWith(service((terms, cuisine) -> {
            assertEquals(List.of("salmon"), terms);
            assertEquals(RecipeCuisine.JAPANESE, cuisine);
            return List.of(recipe(new RecipeGateway.Ingredient("Olive Oil", "10 g", null)));
        }));

        controller.searchRecipes(List.of(salmon()), 200, RecipeCuisine.JAPANESE);

        assertTrue(viewModel.getStatus().contains("Grilled Salmon"));
        assertTrue(viewModel.getStatus().contains("Missing ingredients: Olive Oil"));
        assertTrue(viewModel.getStatus().contains("Main ingredients: 200 kcal"));
        assertEquals("100 g", viewModel.getRows().get(0).amount);
        assertEquals("5 g", viewModel.getRows().get(1).amount);
    }

    @Test
    void omitsMissingWarningWhenAllIngredientsAreSelected() throws Exception {
        RecipeSearchService search = service((terms, cuisine) -> List.of(recipe()));
        RecipeSearchResult result = search.search(List.of(salmon()), 200, RecipeCuisine.ANY);
        assertFalse(result.missingIngredients);
        assertTrue(result.missingIngredientNames.isEmpty());

        controllerWith(search).searchRecipes(List.of(salmon()), 200, RecipeCuisine.ANY);
        assertFalse(viewModel.getStatus().contains("Missing ingredients:"));
        assertEquals("200", viewModel.getRows().get(0).calories);
    }

    @Test
    void usesRecipeCaloriesForUnselectedMainIngredientAndScalesTheWholeMeal() throws Exception {
        RecipeGateway source = gateway("Spoonacular", (terms, cuisine) ->
                List.of(new RecipeGateway.Match("123", "Salmon and Avocado", 1, List.of("Avocado"),
                        List.of(new RecipeGateway.Ingredient("Salmon", "100 g", null),
                                new RecipeGateway.Ingredient("Avocado", "50 g", 50.0)))));
        RecipeSearchService search = new RecipeSearchService(List.of(source), null);
        RecipeSearchResult result = search.search(List.of(salmon()), 500, RecipeCuisine.ANY);
        assertEquals(500, result.calories, 0.0001);
        assertEquals(500, result.rows.stream().mapToDouble(row -> row.calories).sum(), 0.0001);
        assertEquals(400, result.rows.get(0).calories, 0.0001);
        assertEquals(100, result.rows.get(1).calories, 0.0001);
        assertEquals(100, result.rows.get(1).grams, 0.0001);
        assertTrue(result.missingIngredients);
        assertEquals(List.of("Avocado"), result.missingIngredientNames);
    }

    @Test
    void retainsOriginalPortionsWhenNutritionIsUnknown() throws Exception {
        RecipeGateway source = gateway("Spoonacular", (terms, cuisine) ->
                List.of(recipe(new RecipeGateway.Ingredient("Avocado", "50 g", null))));
        RecipeSearchService search = new RecipeSearchService(List.of(source), null);

        controllerWith(search).searchRecipes(List.of(salmon()), 500, RecipeCuisine.ANY);

        assertEquals("Original recipe amounts", viewModel.getTableTitle());
        assertTrue(viewModel.getStatus().contains("Complete nutrition unavailable."));
        assertEquals("200 g", viewModel.getRows().get(0).amount);
        assertEquals("50 g", viewModel.getRows().get(1).amount);
        assertEquals("—", viewModel.getRows().get(1).calories);
    }

    @Test
    void fallsBackToAllCuisinesWhenPreferredCuisineHasNoMatch() throws Exception {
        List<RecipeCuisine> searches = new ArrayList<>();
        RecipeSearchService search = service((terms, cuisine) -> {
            searches.add(cuisine);
            return cuisine == RecipeCuisine.ANY ? List.of(recipe()) : List.of();
        });
        assertNotNull(search.search(List.of(salmon()), 200, RecipeCuisine.THAI));
        assertEquals(List.of(RecipeCuisine.THAI, RecipeCuisine.ANY), searches);
    }

    @Test
    void keepsPreferredCuisineWhenItsRecipeCanBeShownWithoutNutrition() throws Exception {
        List<RecipeCuisine> searches = new ArrayList<>();
        RecipeSearchService search = service((terms, cuisine) -> {
            searches.add(cuisine);
            return List.of(recipe(new RecipeGateway.Ingredient("Avocado", "50 g", null)));
        });
        RecipeSearchResult result = search.search(List.of(salmon()), 500, RecipeCuisine.JAPANESE);
        assertNull(result.calories);
        assertEquals(List.of(RecipeCuisine.JAPANESE), searches);
    }

    @Test
    void rejectsInvalidTargetBeforeCallingGateway() throws Exception {
        AtomicInteger requests = new AtomicInteger();
        RecipeSearchService search = service((terms, cuisine) -> {
            requests.incrementAndGet();
            return List.of(recipe());
        });

        MealGeneratorController controller = controllerWith(search);
        for (double target : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY}) {
            controller.searchRecipes(List.of(salmon()), target, RecipeCuisine.ANY);

            assertEquals(0, requests.get(), "target = " + target);
            assertTrue(viewModel.getRows().isEmpty());
            assertTrue(viewModel.getStatus().contains("positive, finite calorie target"));
        }
    }

    @Test
    void rejectsEmptySelectionBeforeCallingGateway() throws Exception {
        RecipeSearchService search = service((terms, cuisine) -> {
            throw new AssertionError("Recipe gateway should not be called");
        });

        controllerWith(search).searchRecipes(List.of(), 450, RecipeCuisine.ANY);

        assertTrue(viewModel.getRows().isEmpty());
        assertTrue(viewModel.getStatus().contains("Select at least one valid ingredient."));
    }

    @Test
    void clearsResultAfterAnUnsuccessfulSearch() throws Exception {
        AtomicInteger requests = new AtomicInteger();
        RecipeSearchService search = service((terms, cuisine) ->
                requests.getAndIncrement() == 0 ? List.of(recipe()) : List.of());
        MealGeneratorController controller = controllerWith(search);
        controller.searchRecipes(List.of(salmon()), 200, RecipeCuisine.ANY);
        assertEquals(1, viewModel.getRows().size());

        controller.searchRecipes(List.of(salmon()), 200, RecipeCuisine.ANY);

        assertTrue(viewModel.getRows().isEmpty());
        assertTrue(viewModel.getStatus().contains("No recipes found"));
    }

    @Test
    void searchesWithTheBaseNameAndKeepsUserNutritionForTheMatchingFood() throws Exception {
        FoodItem canned = new FoodItem("canned", "Beef, cured, corned beef, canned",
                new NutritionTotals(250, 10, 0, 10));
        RecipeSearchService search = service((terms, cuisine) -> {
            assertEquals(List.of("beef"), terms);
            return List.of(new RecipeGateway.Match("1", "Beef recipe", 1, List.of(),
                    List.of(new RecipeGateway.Ingredient("Beef", "100 g", 100.0))));
        });

        RecipeSearchResult result = search.search(List.of(canned), 500, RecipeCuisine.ANY);

        assertEquals(200, result.rows.get(0).grams, 0.001);
        assertFalse(result.missingIngredients);
    }

    @Test
    void doesNotUseBeefNutritionForStock() throws Exception {
        FoodItem canned = new FoodItem("canned", "Beef, cured, corned beef, canned",
                new NutritionTotals(250, 10, 0, 10));
        RecipeSearchService search = service((terms, cuisine) ->
                List.of(new RecipeGateway.Match("1", "Stock recipe", 1, List.of(),
                        List.of(new RecipeGateway.Ingredient("Beef Stock", "100 g", null)))));

        RecipeSearchResult result = search.search(List.of(canned), 500, RecipeCuisine.ANY);

        assertNull(result.calories);
        assertEquals(List.of("Beef Stock"), result.missingIngredientNames);
    }

    private MealGeneratorController controllerWith(RecipeSearchService search) {
        return new MealGeneratorController(new MealGeneratorInteractor(List::of,
                new MealGeneratorPresenter(viewModel), search));
    }

    private static RecipeSearchService service(
            BiFunction<List<String>, RecipeCuisine, List<RecipeGateway.Match>> find) {
        return new RecipeSearchService(List.of(gateway("TheMealDB", find)), null);
    }

    private static RecipeGateway gateway(
            String source, BiFunction<List<String>, RecipeCuisine, List<RecipeGateway.Match>> find) {
        return new RecipeGateway() {
            @Override
            public String source() {
                return source;
            }

            @Override
            public List<Match> findRecipes(List<String> terms, RecipeCuisine cuisine) {
                return find.apply(terms, cuisine);
            }
        };
    }

    private static FoodItem salmon() {
        return new FoodItem("salmon", "Salmon", new NutritionTotals(200, 20, 0, 10));
    }

    private static RecipeGateway.Match recipe(RecipeGateway.Ingredient... extras) {
        List<RecipeGateway.Ingredient> ingredients = new ArrayList<>();
        ingredients.add(new RecipeGateway.Ingredient("Salmon", "200 g", null));
        ingredients.addAll(List.of(extras));
        return new RecipeGateway.Match("123", "Grilled Salmon", 1, List.of(), ingredients);
    }
}
