package use_case.meal_generator.search_recipe;

import entity.FoodItem;
import entity.NutritionTotals;
import org.junit.jupiter.api.Test;
import use_case.meal_generator.search_recipe.SearchRecipeDataAccessInterface.PortionDataAccess;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Verifies recipe matching, scaling, and fallback behavior with stub providers. */
class SearchRecipeInteractorTest {
    @Test
    void usesRecipeCaloriesForUnselectedMainIngredientAndScalesTheWholeMeal() throws Exception {
        SearchRecipeDataAccessInterface source = gateway("Spoonacular", terms ->
                List.of(new SearchRecipeDataAccessInterface.Match("123", "Salmon and Avocado", 1, List.of("Avocado"),
                        List.of(new SearchRecipeDataAccessInterface.Ingredient("Salmon", "100 g", null),
                                new SearchRecipeDataAccessInterface.Ingredient("Avocado", "50 g", 50.0)))));
        SearchRecipeInteractor search = new SearchRecipeInteractor(List.of(source), null);
        SearchRecipeOutputData result = successfulSearch(search, List.of(salmon()), 500);
        assertEquals(500, result.calories, 0.0001);
        assertEquals(500, result.rows.stream().mapToDouble(row -> row.calories).sum(), 0.0001);
        assertEquals(400, result.rows.get(0).calories, 0.0001);
        assertEquals(100, result.rows.get(1).calories, 0.0001);
        assertEquals(100, result.rows.get(1).grams, 0.0001);
        assertEquals(List.of("Avocado"), result.missingIngredientNames);
    }

    @Test
    void reportsNoMatchesWhenProviderReturnsAnEmptyList() throws Exception {
        RecordingOutput output = new RecordingOutput();
        service(terms -> List.of()).execute(new SearchRecipeInputData(List.of(salmon()), 200), output);

        assertNull(output.result);
        assertTrue(output.failure.contains("No recipes found"));
    }

    @Test
    void keepsOriginalRecipeWhenNutritionIsUnavailable() throws Exception {
        SearchRecipeInteractor search = service(terms ->
                List.of(recipe(new SearchRecipeDataAccessInterface.Ingredient("Avocado", "50 g", null))));

        SearchRecipeOutputData result = successfulSearch(search, List.of(salmon()), 500);

        assertNull(result.calories);
        assertEquals("50 g", result.rows.get(1).originalMeasure);
    }

    @Test
    void scalesWithAnEstimateFromTheSeparatePortionGateway() throws Exception {
        SearchRecipeDataAccessInterface source = gateway("Recipe provider", terms ->
                List.of(recipe(new SearchRecipeDataAccessInterface.Ingredient("Avocado", "50 g", null))));
        PortionDataAccess portions = new PortionDataAccess() {
            @Override
            public double toGrams(String name, double amount, String unit) {
                throw new AssertionError("Gram measures require no external conversion");
            }

            @Override
            public Map<String, Estimate> estimatePortions(List<String> ingredientLines) {
                assertEquals(List.of("50 g Avocado"), ingredientLines);
                return Map.of("50 g Avocado", new Estimate(50, 100.0));
            }
        };

        SearchRecipeOutputData result = successfulSearch(
                new SearchRecipeInteractor(List.of(source), portions), List.of(salmon()), 250);

        assertEquals(250, result.calories, 0.0001);
        assertEquals(25, result.rows.get(1).grams, 0.0001);
        assertEquals(50, result.rows.get(1).calories, 0.0001);
    }

    @Test
    void searchesWithTheBaseNameAndKeepsUserNutritionForTheMatchingFood() throws Exception {
        FoodItem canned = new FoodItem("canned", "Beef, cured, corned beef, canned",
                new NutritionTotals(250, 10, 0, 10));
        SearchRecipeInteractor search = service(terms -> {
            assertEquals(List.of("beef"), terms);
            return List.of(new SearchRecipeDataAccessInterface.Match("1", "Beef recipe", 1, List.of(),
                    List.of(new SearchRecipeDataAccessInterface.Ingredient("Beef", "100 g", 100.0))));
        });

        SearchRecipeOutputData result = successfulSearch(search, List.of(canned), 500);

        assertEquals(200, result.rows.get(0).grams, 0.001);
        assertTrue(result.missingIngredientNames.isEmpty());
    }

    @Test
    void doesNotUseBeefNutritionForStock() throws Exception {
        FoodItem canned = new FoodItem("canned", "Beef, cured, corned beef, canned",
                new NutritionTotals(250, 10, 0, 10));
        SearchRecipeInteractor search = service(terms ->
                List.of(new SearchRecipeDataAccessInterface.Match("1", "Stock recipe", 1, List.of(),
                        List.of(new SearchRecipeDataAccessInterface.Ingredient("Beef Stock", "100 g", null)))));

        SearchRecipeOutputData result = successfulSearch(search, List.of(canned), 500);

        assertNull(result.calories);
        assertEquals(List.of("Beef Stock"), result.missingIngredientNames);
    }

    @Test
    void usesAvailableProviderWhenAnotherProviderFails() throws Exception {
        SearchRecipeInputBoundary service = new SearchRecipeInteractor(List.of(unavailableGateway(),
                gateway("Available provider", terms -> List.of(recipe()))), null);

        SearchRecipeOutputData result = successfulSearch(service, List.of(salmon()), 200);

        assertEquals("Available provider", result.source);
        assertEquals(200.0, result.calories);
    }

    @Test
    void reportsSearchFailureWhenNoProviderIsAvailable() throws Exception {
        SearchRecipeInputBoundary service = new SearchRecipeInteractor(List.of(unavailableGateway()), null);

        RecordingOutput output = new RecordingOutput();
        service.execute(new SearchRecipeInputData(List.of(salmon()), 200), output);

        assertNull(output.result);
        assertTrue(output.failure.contains("No recipes found"));
        assertTrue(output.failure.contains("Unavailable provider search failed"));
    }

    private static SearchRecipeOutputData successfulSearch(
            SearchRecipeInputBoundary search, List<FoodItem> foods, double target) throws InterruptedException {
        RecordingOutput output = new RecordingOutput();
        search.execute(new SearchRecipeInputData(foods, target), output);
        assertNull(output.failure);
        assertNotNull(output.result);
        return output.result;
    }

    private static final class RecordingOutput implements SearchRecipeOutputBoundary {
        private SearchRecipeOutputData result;
        private String failure;

        @Override
        public void prepareSuccessView(SearchRecipeOutputData outputData) {
            result = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failure = errorMessage;
        }
    }

    private static SearchRecipeDataAccessInterface unavailableGateway() {
        return new SearchRecipeDataAccessInterface() {
            @Override
            public String source() {
                return "Unavailable provider";
            }

            @Override
            public List<Match> findRecipes(List<String> terms) throws IOException {
                throw new IOException("HTTP 503");
            }
        };
    }

    private static SearchRecipeInteractor service(
            Function<List<String>, List<SearchRecipeDataAccessInterface.Match>> find) {
        return new SearchRecipeInteractor(List.of(gateway("TheMealDB", find)), null);
    }

    private static SearchRecipeDataAccessInterface gateway(
            String source, Function<List<String>, List<SearchRecipeDataAccessInterface.Match>> find) {
        return new SearchRecipeDataAccessInterface() {
            @Override
            public String source() {
                return source;
            }

            @Override
            public List<Match> findRecipes(List<String> terms) {
                return find.apply(terms);
            }
        };
    }

    private static FoodItem salmon() {
        return new FoodItem("salmon", "Salmon", new NutritionTotals(200, 20, 0, 10));
    }

    private static SearchRecipeDataAccessInterface.Match recipe(SearchRecipeDataAccessInterface.Ingredient... extras) {
        List<SearchRecipeDataAccessInterface.Ingredient> ingredients = new ArrayList<>();
        ingredients.add(new SearchRecipeDataAccessInterface.Ingredient("Salmon", "200 g", null));
        ingredients.addAll(List.of(extras));
        return new SearchRecipeDataAccessInterface.Match("123", "Grilled Salmon", 1, List.of(), ingredients);
    }
}
