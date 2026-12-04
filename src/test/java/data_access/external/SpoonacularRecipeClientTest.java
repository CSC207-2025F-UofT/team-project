package data_access.external;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import use_case.meal_generator.search_recipe.SearchRecipeDataAccessInterface;
import use_case.meal_generator.search_recipe.SearchRecipeDataAccessInterface.PortionDataAccess;

import java.io.IOException;
import java.net.URI;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Verifies Spoonacular ingredient parsing when nutrition or measurement data is missing. */
class SpoonacularRecipeClientTest {
    @Test
    void keepsOriginalMeasureWhenNutritionAndMetricAreExplicitlyNull() {
        var json = JsonParser.parseString("{\"nutrition\":null,\"extendedIngredients\":["
                + "{\"id\":1,\"name\":\"Salmon\",\"original\":\"100 g salmon\","
                + "\"measures\":{\"metric\":null}}]}").getAsJsonObject();

        var ingredients = SpoonacularRecipeClient.parseIngredients(json);

        assertEquals(1, ingredients.size());
        assertEquals("Salmon", ingredients.get(0).name);
        assertEquals("100 g salmon", ingredients.get(0).measure);
        assertNull(ingredients.get(0).calories);
    }

    @Test
    void convertsNutritionPerServingToNutritionForTheOriginalRecipe() {
        var json = JsonParser.parseString("{\"servings\":2,\"nutrition\":{\"ingredients\":["
                + "{\"id\":1,\"nutrients\":[{\"name\":\"Calories\",\"amount\":123}]}]},"
                + "\"extendedIngredients\":[{\"id\":1,\"name\":\"Salmon\","
                + "\"measures\":{\"metric\":{\"amount\":100,\"unitShort\":\"g\"}}}]}")
                .getAsJsonObject();

        var ingredients = SpoonacularRecipeClient.parseIngredients(json);

        assertEquals("100 g", ingredients.get(0).measure);
        assertEquals(246, ingredients.get(0).calories, 0.001);
    }

    @Test
    void returnsNoIngredientsWhenIngredientDetailsAreMissing() {
        var response = JsonParser.parseString("{\"servings\":2}").getAsJsonObject();

        assertTrue(SpoonacularRecipeClient.parseIngredients(response).isEmpty());
    }

    @Test
    void rejectsUnavailableGramConversionAndReturnsAnEmptyMapForMissingEstimates() throws Exception {
        PortionDataAccess portions = new SpoonacularRecipeClient("test-key", request -> {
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
            SearchRecipeDataAccessInterface client = provider.client(path -> {
                throw new AssertionError("Empty terms must not send a request");
            });

            assertTrue(client.findRecipes(List.of()).isEmpty());
        }

        @ParameterizedTest
        @EnumSource(Provider.class)
        void noMatchesReturnAnEmptyList(Provider provider) throws Exception {
            SearchRecipeDataAccessInterface client = provider.client(path -> provider.emptyResponse);

            assertTrue(client.findRecipes(List.of("salmon")).isEmpty());
        }

        @ParameterizedTest
        @EnumSource(Provider.class)
        void recipeDetailsKeepTheMeasureAndRepresentUnknownCaloriesAsNull(Provider provider) throws Exception {
            SearchRecipeDataAccessInterface client = provider.client(path -> provider.salmonResponse(path, true));
            List<SearchRecipeDataAccessInterface.Match> matches = client.findRecipes(List.of("salmon"));
            assertEquals(1, matches.size());
            assertEquals("Salmon Dinner", matches.get(0).title);

            List<SearchRecipeDataAccessInterface.Ingredient> ingredients = client.loadIngredients(matches.get(0));

            assertEquals(1, ingredients.size());
            assertEquals("Salmon", ingredients.get(0).name);
            assertEquals("100 g", ingredients.get(0).measure);
            assertNull(ingredients.get(0).calories);
        }

        @ParameterizedTest
        @EnumSource(Provider.class)
        void missingMeasureBecomesAnEmptyString(Provider provider) throws Exception {
            SearchRecipeDataAccessInterface client = provider.client(path -> provider.salmonResponse(path, false));
            SearchRecipeDataAccessInterface.Match match = client.findRecipes(List.of("salmon")).get(0);

            assertEquals("", client.loadIngredients(match).get(0).measure);
        }

        @ParameterizedTest
        @EnumSource(Provider.class)
        void transportFailureIsDistinguishedFromNoMatches(Provider provider) {
            IOException failure = new IOException("Service unavailable");
            SearchRecipeDataAccessInterface client = provider.client(path -> {
                throw failure;
            });

            assertSame(failure, assertThrows(IOException.class, () -> client.findRecipes(List.of("salmon"))));
        }

        @ParameterizedTest
        @EnumSource(Provider.class)
        void interruptionIsPropagatedToTheCaller(Provider provider) {
            InterruptedException interruption = new InterruptedException("Cancelled");
            SearchRecipeDataAccessInterface client = provider.client(path -> {
                throw interruption;
            });

            assertSame(interruption,
                    assertThrows(InterruptedException.class, () -> client.findRecipes(List.of("salmon"))));
        }
    }

    private enum Provider {
        THE_MEAL_DB("{\"meals\":null}") {
            @Override
            SearchRecipeDataAccessInterface client(BodyFixture fixture) {
                return new TheMealDbClient(null, URI.create("https://recipe.test/"),
                        uri -> fixture.body(uri.getPath()));
            }

            @Override
            String salmonResponse(String path, boolean hasMeasure) {
                if (path.endsWith("/filter.php")) {
                    return "{\"meals\":[{\"idMeal\":\"1\"}]}";
                }
                if (path.endsWith("/lookup.php")) {
                    String measure = hasMeasure ? ",\"strMeasure1\":\"100 g\"" : "";
                    return "{\"meals\":[{\"idMeal\":\"1\",\"strMeal\":\"Salmon Dinner\","
                            + "\"strIngredient1\":\"Salmon\"" + measure + "}]}";
                }
                throw new AssertionError("Unexpected TheMealDB request: " + path);
            }
        },
        SPOONACULAR("[]") {
            @Override
            SearchRecipeDataAccessInterface client(BodyFixture fixture) {
                return new SpoonacularRecipeClient("test-key",
                        request -> fixture.body(request.uri().getPath()));
            }

            @Override
            String salmonResponse(String path, boolean hasMeasure) {
                if (path.equals("/recipes/findByIngredients")) {
                    return "[{\"id\":1,\"title\":\"Salmon Dinner\",\"usedIngredientCount\":1}]";
                }
                if (path.equals("/recipes/1/information")) {
                    String measure = hasMeasure
                            ? ",\"measures\":{\"metric\":{\"amount\":100,\"unitShort\":\"g\"}}" : "";
                    return "{\"extendedIngredients\":[{\"id\":1,\"name\":\"Salmon\"" + measure + "}]}";
                }
                throw new AssertionError("Unexpected Spoonacular request: " + path);
            }
        };

        private final String emptyResponse;

        Provider(String emptyResponse) {
            this.emptyResponse = emptyResponse;
        }

        abstract SearchRecipeDataAccessInterface client(BodyFixture fixture);

        abstract String salmonResponse(String path, boolean hasMeasure);
    }

    @FunctionalInterface
    private interface BodyFixture {
        String body(String path) throws IOException, InterruptedException;
    }
}
