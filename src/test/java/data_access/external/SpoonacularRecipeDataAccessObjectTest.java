package data_access.external;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchDataAccessInterface.PortionDataAccess;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchDataAccessInterface;

/** Verifies Spoonacular ingredient parsing when nutrition or measurement data is missing. */
class SpoonacularRecipeDataAccessObjectTest {
    @Test
    void keepsOriginalMeasureWhenNutritionAndMetricAreExplicitlyNull() {
        var json = JsonParser.parseString("{\"nutrition\":null,\"extendedIngredients\":["
                + "{\"id\":1,\"name\":\"Salmon\",\"original\":\"100 g salmon\","
                + "\"measures\":{\"metric\":null}}]}").getAsJsonObject();

        var ingredients = SpoonacularRecipeDataAccessObject.parseIngredients(json);

        assertEquals(1, ingredients.size());
        assertEquals("Salmon", ingredients.get(0).name);
        assertEquals("100 g salmon", ingredients.get(0).measure);
        assertNull(ingredients.get(0).calories);
    }

    @Test
    void convertsNutritionPerServingToNutritionForTheOriginalRecipe() {
        var json = JsonParser.parseString("{\"servings\":2,\"nutrition\":{\"ingredients\":["
                + "{\"id\":1,\"nutrients\":[{\"name\":\"Calories\",\"amount\":123},"
                + "{\"name\":\"Protein\",\"amount\":10,\"unit\":\"g\"},"
                + "{\"name\":\"Carbohydrates\",\"amount\":0,\"unit\":\"g\"},"
                + "{\"name\":\"Fat\",\"amount\":5,\"unit\":\"g\"}]}]},"
                + "\"extendedIngredients\":[{\"id\":1,\"name\":\"Salmon\","
                + "\"measures\":{\"metric\":{\"amount\":100,\"unitShort\":\"g\"}}}]}")
                .getAsJsonObject();

        var ingredients = SpoonacularRecipeDataAccessObject.parseIngredients(json);

        assertEquals("100 g", ingredients.get(0).measure);
        assertEquals(246, ingredients.get(0).calories, 0.001);
        assertEquals(20.0, ingredients.get(0).macros.protein);
        assertEquals(0.0, ingredients.get(0).macros.carbs);
        assertEquals(10.0, ingredients.get(0).macros.fat);
    }

    @Test
    void preservesTheRecipeMeasureAlongsideTheProviderConversion() {
        var json = JsonParser.parseString("{\"extendedIngredients\":[{\"id\":1,\"name\":\"olive oil\","
                + "\"original\":\"1 tablespoon olive oil\","
                + "\"measures\":{\"metric\":{\"amount\":13.5,\"unitShort\":\"g\"}}}]}")
                .getAsJsonObject();

        var oil = SpoonacularRecipeDataAccessObject.parseIngredients(json).get(0);
        assertEquals("1 tablespoon olive oil", oil.measure);
        assertEquals("13.5 g", oil.conversionMeasure);
    }

    @Test
    void returnsNoIngredientsWhenIngredientDetailsAreMissing() {
        var response = JsonParser.parseString("{\"servings\":2}").getAsJsonObject();

        assertTrue(SpoonacularRecipeDataAccessObject.parseIngredients(response).isEmpty());
    }

    @Test
    void formatsStructuredStepsFromTheExistingRecipeDetailsRequest() throws Exception {
        SpoonacularRecipeDataAccessObject client = new SpoonacularRecipeDataAccessObject("test-key", request -> {
            assertEquals("/recipes/1/information", request.uri().getPath());
            return "{\"instructions\":\"<p>Cook the salmon.</p>\",\"analyzedInstructions\":["
                    + "{\"steps\":[{\"step\":\"Season the salmon.\"},{\"step\":\"Roast it.\"}]}]}";
        });
        RecipeSearchDataAccessInterface.Match match = new RecipeSearchDataAccessInterface.Match(
                "1", "Salmon Dinner", 1, List.of(), List.of());

        assertEquals("1. Season the salmon.\n2. Roast it.", client.loadRecipeDetails(match).instructions);
    }

    @Test
    void rejectsUnavailableGramConversionAndReturnsAnEmptyMapForMissingEstimates() throws Exception {
        PortionDataAccess portions = new SpoonacularRecipeDataAccessObject("test-key", request -> {
            if (request.uri().getPath().equals("/recipes/convert")) {
                return "{}";
            }
            assertEquals("/recipes/parseIngredients", request.uri().getPath());
            return "[]";
        });

        assertEquals(25.0, portions.toGrams("salmon", 25, "g"));
        assertThrows(IOException.class, () -> portions.toGrams("salmon", 1, "cup"));
        assertTrue(portions.estimatePortions(List.of("1 cup salmon")).isEmpty());
    }

    @Nested
    class SharedRecipeProviderContract {
        @ParameterizedTest
        @EnumSource(Provider.class)
        void emptyTermsRequireNoRequest(Provider provider) throws Exception {
            RecipeSearchDataAccessInterface client = provider.client(path -> {
                throw new AssertionError("Empty terms must not send a request");
            });

            assertTrue(client.findRecipes(List.of()).isEmpty());
        }

        @ParameterizedTest
        @EnumSource(Provider.class)
        void noMatchesReturnAnEmptyList(Provider provider) throws Exception {
            RecipeSearchDataAccessInterface client = provider.client(path -> provider.emptyResponse);

            assertTrue(client.findRecipes(List.of("salmon")).isEmpty());
        }

        @ParameterizedTest
        @EnumSource(Provider.class)
        void recipeDetailsKeepTheMeasureInstructionsAndUnknownCalories(Provider provider) throws Exception {
            RecipeSearchDataAccessInterface client = provider.client(path -> provider.salmonResponse(path, true));
            List<RecipeSearchDataAccessInterface.Match> matches = client.findRecipes(List.of("salmon"));
            assertEquals(1, matches.size());
            assertEquals("Salmon Dinner", matches.get(0).title);

            RecipeSearchDataAccessInterface.RecipeDetails details = client.loadRecipeDetails(matches.get(0));
            List<RecipeSearchDataAccessInterface.Ingredient> ingredients = details.ingredients;

            assertEquals(1, ingredients.size());
            assertEquals("Salmon", ingredients.get(0).name);
            assertEquals("100 g", ingredients.get(0).measure);
            assertNull(ingredients.get(0).calories);
            assertEquals("Cook the salmon.", details.instructions);
        }

        @ParameterizedTest
        @EnumSource(Provider.class)
        void missingMeasureAndInstructionsBecomeEmptyStrings(Provider provider) throws Exception {
            RecipeSearchDataAccessInterface client = provider.client(path -> provider.salmonResponse(path, false));
            RecipeSearchDataAccessInterface.Match match = client.findRecipes(List.of("salmon")).get(0);

            RecipeSearchDataAccessInterface.RecipeDetails details = client.loadRecipeDetails(match);
            assertEquals("", details.ingredients.get(0).measure);
            assertEquals("", details.instructions);
        }

        @ParameterizedTest
        @EnumSource(Provider.class)
        void transportFailureIsDistinguishedFromNoMatches(Provider provider) {
            IOException failure = new IOException("Service unavailable");
            RecipeSearchDataAccessInterface client = provider.client(path -> {
                throw failure;
            });

            assertSame(failure, assertThrows(IOException.class, () -> client.findRecipes(List.of("salmon"))));
        }

        @ParameterizedTest
        @EnumSource(Provider.class)
        void interruptionIsPropagatedToTheCaller(Provider provider) {
            InterruptedException interruption = new InterruptedException("Cancelled");
            RecipeSearchDataAccessInterface client = provider.client(path -> {
                throw interruption;
            });

            assertSame(interruption,
                    assertThrows(InterruptedException.class, () -> client.findRecipes(List.of("salmon"))));
        }
    }

    private enum Provider {
        THE_MEAL_DB("{\"meals\":null}") {
            @Override
            RecipeSearchDataAccessInterface client(BodyFixture fixture) {
                return new TheMealDBRecipeDataAccessObject(null, URI.create("https://recipe.test/"),
                        uri -> fixture.body(uri.getPath()));
            }

            @Override
            String salmonResponse(String path, boolean hasRecipeDetails) {
                if (path.endsWith("/filter.php")) {
                    return "{\"meals\":[{\"idMeal\":\"1\"}]}";
                }
                if (path.endsWith("/lookup.php")) {
                    String details = hasRecipeDetails
                            ? ",\"strMeasure1\":\"100 g\",\"strInstructions\":\"Cook the salmon.\"" : "";
                    return "{\"meals\":[{\"idMeal\":\"1\",\"strMeal\":\"Salmon Dinner\","
                            + "\"strIngredient1\":\"Salmon\"" + details + "}]}";
                }
                throw new AssertionError("Unexpected TheMealDB request: " + path);
            }
        },
        SPOONACULAR("[]") {
            @Override
            RecipeSearchDataAccessInterface client(BodyFixture fixture) {
                return new SpoonacularRecipeDataAccessObject("test-key",
                        request -> fixture.body(request.uri().getPath()));
            }

            @Override
            String salmonResponse(String path, boolean hasRecipeDetails) {
                if (path.equals("/recipes/findByIngredients")) {
                    return "[{\"id\":1,\"title\":\"Salmon Dinner\",\"usedIngredientCount\":1}]";
                }
                if (path.equals("/recipes/1/information")) {
                    String measure = hasRecipeDetails
                            ? ",\"measures\":{\"metric\":{\"amount\":100,\"unitShort\":\"g\"}}" : "";
                    String instructions = hasRecipeDetails ? ",\"instructions\":\"Cook the salmon.\"" : "";
                    return "{\"extendedIngredients\":[{\"id\":1,\"name\":\"Salmon\"" + measure + "}]"
                            + instructions + "}";
                }
                throw new AssertionError("Unexpected Spoonacular request: " + path);
            }
        };

        private final String emptyResponse;

        Provider(String emptyResponse) {
            this.emptyResponse = emptyResponse;
        }

        abstract RecipeSearchDataAccessInterface client(BodyFixture fixture);

        abstract String salmonResponse(String path, boolean hasRecipeDetails);
    }

    @FunctionalInterface
    private interface BodyFixture {
        String body(String path) throws IOException, InterruptedException;
    }
}
