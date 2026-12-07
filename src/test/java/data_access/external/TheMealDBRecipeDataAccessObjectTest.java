package data_access.external;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.ArrayList;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Verifies TheMealDB lookup behavior and handling of invalid or unavailable responses. */
class TheMealDBRecipeDataAccessObjectTest {
    private final List<String> requests = new ArrayList<>();

    @Test
    void searchesSixIngredientsAndLooksUpOnlyThreeRecipes() throws Exception {
        TheMealDBRecipeDataAccessObject client = clientReturning(request -> {
            if (request.startsWith("/1/filter.php?")) {
                return "{\"meals\":[{\"idMeal\":\"101\"},{\"idMeal\":\"102\"},"
                        + "{\"idMeal\":\"103\"},{\"idMeal\":\"104\"}]}";
            }

            String id = request.substring(request.indexOf('=') + 1);
            return "{\"meals\":[{\"idMeal\":\"" + id + "\"}]}";
        });

        var recipes = client.findRecipes(
                List.of("egg", "milk", "flour", "butter", "salt", "chicken breast", "rice"));

        assertEquals(3, recipes.size());
        assertEquals(List.of(
                "/1/filter.php?i=egg",
                "/1/filter.php?i=milk",
                "/1/filter.php?i=flour",
                "/1/filter.php?i=butter",
                "/1/filter.php?i=salt",
                "/1/filter.php?i=chicken_breast",
                "/1/lookup.php?i=101",
                "/1/lookup.php?i=102",
                "/1/lookup.php?i=103"
        ), requests);
    }

    @Test
    void searchesByNameWhenIngredientFilterReturnsNoMeals() throws Exception {
        TheMealDBRecipeDataAccessObject client = clientReturning(request ->
                request.equals("/1/search.php?s=omelette")
                        ? "{\"meals\":[{\"idMeal\":\"201\",\"strMeal\":\"Omelette\"}]}"
                        : "{\"meals\":null}");

        var recipes = client.findRecipes(List.of("omelette"));

        assertEquals(1, recipes.size());
        assertEquals("Omelette", recipes.get(0).title);
        assertEquals(List.of(
                "/1/filter.php?i=omelette",
                "/1/search.php?s=omelette"
        ), requests);
    }

    @Test
    void rejectsMalformedResponse() {
        TheMealDBRecipeDataAccessObject client = clientReturning(request -> "{\"meals\":");

        IOException failure = assertThrows(IOException.class,
                () -> client.findRecipes(List.of("egg")));

        assertTrue(failure.getMessage().contains("invalid JSON"));
    }

    @Test
    void rejectsUnexpectedResponseShape() {
        TheMealDBRecipeDataAccessObject client = clientReturning(request -> "[]");

        IOException failure = assertThrows(IOException.class,
                () -> client.findRecipes(List.of("egg")));

        assertTrue(failure.getMessage().contains("unexpected response"));
    }

    @Test
    void returnsNoRecipesWhenMealsAreAbsent() throws Exception {
        TheMealDBRecipeDataAccessObject client = clientReturning(request -> "{}");

        assertTrue(client.findRecipes(List.of("egg")).isEmpty());
    }

    @Test
    void reportsUnavailableService() {
        TheMealDBRecipeDataAccessObject client = new TheMealDBRecipeDataAccessObject(null, URI.create("https://recipe.test/"), uri -> {
            throw new IOException("HTTP 503");
        });

        IOException failure = assertThrows(IOException.class,
                () -> client.findRecipes(List.of("egg")));

        assertEquals("HTTP 503", failure.getMessage());
    }

    private TheMealDBRecipeDataAccessObject clientReturning(Function<String, String> responseFor) {
        return new TheMealDBRecipeDataAccessObject(null, URI.create("https://recipe.test/"), uri -> {
            String request = uri.getRawPath() + "?" + uri.getRawQuery();
            requests.add(request);
            return responseFor.apply(request);
        });
    }
}
