package use_case.meal_generator.search_recipe;

import entity.FoodItem;
import entity.NutritionTotals;
import org.junit.jupiter.api.Test;
import use_case.meal_generator.search_recipe.SearchRecipeDataAccessInterface.Macros;
import use_case.meal_generator.search_recipe.SearchRecipeDataAccessInterface.PortionDataAccess;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.spi.ToolProvider;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Verifies recipe matching, scaling, and fallback behavior with stub providers. */
class SearchRecipeInteractorTest {
    @Test
    void compiledMealGeneratorUseCasesOnlyDependInward() throws Exception {
        Path classes = Path.of(SearchRecipeInteractor.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        var analyzer = ToolProvider.findFirst("jdeps").orElseThrow();
        StringWriter report = new StringWriter();
        PrintWriter output = new PrintWriter(report);
        String useCases = "use_case.meal_generator.";
        int exitCode = analyzer.run(output, output, "-verbose:class", "-filter:none", "-include",
                "use_case[.]meal_generator[.].*", classes.toString());
        assertEquals(0, exitCode, report::toString);

        List<String> dependencies = report.toString().lines().map(String::strip)
                .filter(line -> line.startsWith(useCases) && line.contains(" -> "))
                .map(line -> line.split("\\s+")[2])
                .collect(Collectors.toList());
        assertTrue(dependencies.contains("entity.FoodItem"), report::toString);
        List<String> outward = dependencies.stream()
                .filter(target -> !(target.startsWith(useCases) || target.startsWith("entity.")
                        || target.startsWith("java.") && !target.startsWith("java.awt.")))
                .distinct()
                .collect(Collectors.toList());
        assertEquals(List.of(), outward);

        String savePackage = useCases + "save_generated_dish.";
        List<String> crossUseCase = report.toString().lines().map(String::strip)
                .filter(line -> line.startsWith(useCases) && line.contains(" -> "))
                .filter(line -> {
                    String[] edge = line.split("\\s+");
                    return edge[2].startsWith(useCases)
                            && edge[0].startsWith(savePackage) != edge[2].startsWith(savePackage);
                })
                .collect(Collectors.toList());
        assertEquals(List.of(), crossUseCase);
    }

    @Test
    void usesRecipeCaloriesForUnselectedMainIngredientAndScalesTheWholeMeal() throws Exception {
        SearchRecipeDataAccessInterface source = gateway("Spoonacular", terms ->
                List.of(new SearchRecipeDataAccessInterface.Match("123", "Salmon and Avocado", 1, List.of("Avocado"),
                        List.of(new SearchRecipeDataAccessInterface.Ingredient("Salmon", "100 g", null),
                                new SearchRecipeDataAccessInterface.Ingredient(
                                        "Avocado", "50 g", 50.0, new Macros(1.0, 4.0, null))))));
        SearchRecipeInteractor search = new SearchRecipeInteractor(List.of(source), null);
        SearchRecipeOutputData result = successfulSearch(search, List.of(salmon()), 500);
        assertEquals(500, result.calories, 0.0001);
        assertEquals(500, result.rows.stream().mapToDouble(row -> row.calories).sum(), 0.0001);
        assertEquals(400, result.rows.get(0).calories, 0.0001);
        assertEquals(100, result.rows.get(1).calories, 0.0001);
        assertEquals(100, result.rows.get(1).grams, 0.0001);
        assertEquals(40.0, result.rows.get(0).macros.protein);
        assertEquals(0.0, result.rows.get(0).macros.carbs);
        assertEquals(20.0, result.rows.get(0).macros.fat);
        assertEquals(2.0, result.rows.get(1).macros.protein);
        assertEquals(8.0, result.rows.get(1).macros.carbs);
        assertNull(result.rows.get(1).macros.fat);
        assertEquals(List.of("Avocado"), result.missingIngredientNames);
    }

    @Test
    void reportsNoMatchesWhenProviderReturnsAnEmptyList() throws Exception {
        var request = new SearchRecipeInputData(List.of(salmon()), 200);
        IOException failure = assertThrows(IOException.class, () -> service(terms -> List.of()).search(request));

        assertTrue(failure.getMessage().contains("No recipes found"));
    }

    @Test
    void returnsAtMostThreeRecipesWithScaledCandidatesFirst() throws Exception {
        SearchRecipeDataAccessInterface.Ingredient scaled =
                new SearchRecipeDataAccessInterface.Ingredient("Salmon", "100 g", null);
        SearchRecipeDataAccessInterface.Ingredient original =
                new SearchRecipeDataAccessInterface.Ingredient("Salmon", "", null);
        SearchRecipeInteractor search = service(terms -> List.of(
                new SearchRecipeDataAccessInterface.Match("1", "First original", 1, List.of(),
                        List.of(original), "First original steps"),
                new SearchRecipeDataAccessInterface.Match("2", "First scaled", 1, List.of(),
                        List.of(scaled), "First scaled steps"),
                new SearchRecipeDataAccessInterface.Match("3", "Second scaled", 1, List.of(),
                        List.of(scaled), "Second scaled steps"),
                new SearchRecipeDataAccessInterface.Match("4", "Second original", 1, List.of(),
                        List.of(original), "Second original steps")));

        SearchRecipeOutputData output = successfulSearch(search, List.of(salmon()), 200);

        assertEquals(List.of("First scaled", "Second scaled", "First original"),
                output.recipes.stream().map(recipe -> recipe.title).collect(Collectors.toList()));
        assertEquals("Second scaled steps", output.recipes.get(1).instructions);
        assertNull(output.recipes.get(2).calories);
    }

    @Test
    void keepsOriginalRecipeWhenNutritionIsUnavailable() throws Exception {
        SearchRecipeInteractor search = service(terms ->
                List.of(recipe(new SearchRecipeDataAccessInterface.Ingredient("Avocado", "50 g", null))));

        SearchRecipeOutputData result = successfulSearch(search, List.of(salmon()), 500);

        assertNull(result.calories);
        assertEquals("50 g", result.rows.get(1).originalMeasure);
        assertEquals(40.0, result.rows.get(0).macros.protein);
        assertNull(result.rows.get(1).macros.protein);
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
                return Map.of("50 g Avocado", new Estimate(50, 100.0, new Macros(2.0, 6.0, 8.0)));
            }
        };

        SearchRecipeOutputData result = successfulSearch(
                new SearchRecipeInteractor(List.of(source), portions), List.of(salmon()), 250);

        assertEquals(250, result.calories, 0.0001);
        assertEquals(25, result.rows.get(1).grams, 0.0001);
        assertEquals(50, result.rows.get(1).calories, 0.0001);
        assertEquals(1.0, result.rows.get(1).macros.protein);
        assertEquals(3.0, result.rows.get(1).macros.carbs);
        assertEquals(4.0, result.rows.get(1).macros.fat);
    }

    @Test
    void usesWeightConversionForPieceAmountsOnlyWhenAvailable() throws Exception {
        SearchRecipeDataAccessInterface source = gateway("Recipe provider", terms -> List.of(
                new SearchRecipeDataAccessInterface.Match("123", "Salmon fillets", 1, List.of(),
                        List.of(new SearchRecipeDataAccessInterface.Ingredient("Salmon", "2", null)))));
        SearchRecipeOutputData withoutWeight = successfulSearch(
                new SearchRecipeInteractor(List.of(source), null), List.of(salmon()), 300);
        assertEquals("2", withoutWeight.rows.get(0).originalMeasure);
        assertNull(withoutWeight.rows.get(0).macros.protein);

        PortionDataAccess portions = new PortionDataAccess() {
            @Override
            public double toGrams(String name, double amount, String unit) {
                assertEquals("Salmon", name);
                assertEquals(2.0, amount);
                assertEquals("piece", unit);
                return 240;
            }

            @Override
            public Map<String, Estimate> estimatePortions(List<String> ingredientLines) {
                throw new AssertionError("Known weight and Food Bank nutrition need no second lookup");
            }
        };
        SearchRecipeOutputData withWeight = successfulSearch(
                new SearchRecipeInteractor(List.of(source), portions), List.of(salmon()), 300);
        assertEquals(150.0, withWeight.rows.get(0).grams);
        assertEquals(30.0, withWeight.rows.get(0).macros.protein);
        assertEquals(0.0, withWeight.rows.get(0).macros.carbs);
        assertEquals(15.0, withWeight.rows.get(0).macros.fat);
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

        var request = new SearchRecipeInputData(List.of(salmon()), 200);
        IOException failure = assertThrows(IOException.class, () -> service.search(request));

        assertTrue(failure.getMessage().contains("No recipes found"));
        assertTrue(failure.getMessage().contains("Unavailable provider search failed"));
    }

    private static SearchRecipeOutputData successfulSearch(
            SearchRecipeInputBoundary search, List<FoodItem> foods, double target)
            throws IOException, InterruptedException {
        return search.search(new SearchRecipeInputData(foods, target));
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
