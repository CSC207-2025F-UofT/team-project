package data_access.external;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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
}
