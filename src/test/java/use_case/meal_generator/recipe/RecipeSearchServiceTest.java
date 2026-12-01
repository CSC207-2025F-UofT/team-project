package use_case.meal_generator.recipe;

import entity.FoodItem;
import entity.NutritionTotals;
import org.junit.jupiter.api.Test;
import use_case.meal_generator.generate.MealGeneratorOutputData;
import use_case.meal_generator.RecipeCuisine;
import use_case.meal_generator.RecipeSearch;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Verifies recipe matching, scaling, and fallback behavior with stub providers. */
class RecipeSearchServiceTest {
    @Test
    void usesRecipeCaloriesForUnselectedMainIngredientAndScalesTheWholeMeal() throws Exception {
        RecipeDataAccessInterface source = gateway("Spoonacular", (terms, cuisine) ->
                List.of(new RecipeDataAccessInterface.Match("123", "Salmon and Avocado", 1, List.of("Avocado"),
                        List.of(new RecipeDataAccessInterface.Ingredient("Salmon", "100 g", null),
                                new RecipeDataAccessInterface.Ingredient("Avocado", "50 g", 50.0)))));
        RecipeSearchService search = new RecipeSearchService(List.of(source), null);
        MealGeneratorOutputData result = search.search(List.of(salmon()), 500, RecipeCuisine.ANY);
        assertEquals(500, result.calories, 0.0001);
        assertEquals(500, result.rows.stream().mapToDouble(row -> row.calories).sum(), 0.0001);
        assertEquals(400, result.rows.get(0).calories, 0.0001);
        assertEquals(100, result.rows.get(1).calories, 0.0001);
        assertEquals(100, result.rows.get(1).grams, 0.0001);
        assertEquals(List.of("Avocado"), result.missingIngredientNames);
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
            return List.of(recipe(new RecipeDataAccessInterface.Ingredient("Avocado", "50 g", null)));
        });
        MealGeneratorOutputData result = search.search(List.of(salmon()), 500, RecipeCuisine.JAPANESE);
        assertNull(result.calories);
        assertEquals(List.of(RecipeCuisine.JAPANESE), searches);
    }

    @Test
    void searchesWithTheBaseNameAndKeepsUserNutritionForTheMatchingFood() throws Exception {
        FoodItem canned = new FoodItem("canned", "Beef, cured, corned beef, canned",
                new NutritionTotals(250, 10, 0, 10));
        RecipeSearchService search = service((terms, cuisine) -> {
            assertEquals(List.of("beef"), terms);
            return List.of(new RecipeDataAccessInterface.Match("1", "Beef recipe", 1, List.of(),
                    List.of(new RecipeDataAccessInterface.Ingredient("Beef", "100 g", 100.0))));
        });

        MealGeneratorOutputData result = search.search(List.of(canned), 500, RecipeCuisine.ANY);

        assertEquals(200, result.rows.get(0).grams, 0.001);
        assertTrue(result.missingIngredientNames.isEmpty());
    }

    @Test
    void doesNotUseBeefNutritionForStock() throws Exception {
        FoodItem canned = new FoodItem("canned", "Beef, cured, corned beef, canned",
                new NutritionTotals(250, 10, 0, 10));
        RecipeSearchService search = service((terms, cuisine) ->
                List.of(new RecipeDataAccessInterface.Match("1", "Stock recipe", 1, List.of(),
                        List.of(new RecipeDataAccessInterface.Ingredient("Beef Stock", "100 g", null)))));

        MealGeneratorOutputData result = search.search(List.of(canned), 500, RecipeCuisine.ANY);

        assertNull(result.calories);
        assertEquals(List.of("Beef Stock"), result.missingIngredientNames);
    }

    @Test
    void usesAvailableProviderWhenAnotherProviderFails() throws Exception {
        RecipeSearch service = new RecipeSearchService(List.of(unavailableGateway(),
                gateway("Available provider", (terms, cuisine) -> List.of(recipe()))), null);

        MealGeneratorOutputData result = service.search(List.of(salmon()), 200, RecipeCuisine.ANY);

        assertEquals("Available provider", result.source);
        assertEquals(200.0, result.calories);
    }

    @Test
    void reportsSearchFailureWhenNoProviderIsAvailable() {
        RecipeSearch service = new RecipeSearchService(List.of(unavailableGateway()), null);

        IOException failure = assertThrows(IOException.class,
                () -> service.search(List.of(salmon()), 200, RecipeCuisine.ANY));

        assertTrue(failure.getMessage().contains("No recipes found"));
        assertTrue(failure.getMessage().contains("Unavailable provider search failed"));
    }

    private static RecipeDataAccessInterface unavailableGateway() {
        return new RecipeDataAccessInterface() {
            @Override
            public String source() {
                return "Unavailable provider";
            }

            @Override
            public List<Match> findRecipes(List<String> terms, RecipeCuisine cuisine) throws IOException {
                throw new IOException("HTTP 503");
            }
        };
    }

    private static RecipeSearchService service(
            BiFunction<List<String>, RecipeCuisine, List<RecipeDataAccessInterface.Match>> find) {
        return new RecipeSearchService(List.of(gateway("TheMealDB", find)), null);
    }

    private static RecipeDataAccessInterface gateway(
            String source, BiFunction<List<String>, RecipeCuisine, List<RecipeDataAccessInterface.Match>> find) {
        return new RecipeDataAccessInterface() {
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

    private static RecipeDataAccessInterface.Match recipe(RecipeDataAccessInterface.Ingredient... extras) {
        List<RecipeDataAccessInterface.Ingredient> ingredients = new ArrayList<>();
        ingredients.add(new RecipeDataAccessInterface.Ingredient("Salmon", "200 g", null));
        ingredients.addAll(List.of(extras));
        return new RecipeDataAccessInterface.Match("123", "Grilled Salmon", 1, List.of(), ingredients);
    }
}
