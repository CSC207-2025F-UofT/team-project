package use_case.meal_generator.generate_meal.recipe_search;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** Tests mass conversion and ambiguous recipe measure handling. */
class RecipeMeasureTest {
    @ParameterizedTest
    @CsvSource({
        "'250g, chopped', 250",
        "'1½ kg (trimmed)', 1500",
        "'1-1/2 lbs', 680.388555",
        "'3 / 4 oz, diced', 21.26214234375",
        "'about .5 kilogram', 500"
    })
    void convertsExplicitMassWithRecipeAnnotations(String measure, double grams) {
        assertEquals(grams, RecipeMeasure.parse(measure, "ingredient").massGrams(), 1e-9);
    }

    @Test
    void separatesFluidOuncesFromMassAndUsesIngredientSpecificReferences() {
        RecipeMeasure fluid = RecipeMeasure.parse("½ fl. oz. of oil", "olive oil");
        assertNull(fluid.massGrams());
        assertEquals("fluid ounce", fluid.providerUnit());
        RecipeMeasure spoon = RecipeMeasure.parse("2 tbs, divided", "olive oil");
        assertEquals(27.0, spoon.referenceGrams("olive oil"));
        assertEquals(32.0, spoon.referenceGrams("soy sauce"));
        assertNull(spoon.referenceGrams("eggplant"));
    }

    @Test
    void honorsSizeAndKeepsAmbiguousAmountsUnresolved() {
        assertEquals(50.0, RecipeMeasure.parse("1 large egg, beaten", "egg").referenceGrams("egg"));
        assertEquals(88.0, RecipeMeasure.parse("2 medium eggs", "egg").referenceGrams("egg"));
        assertNull(RecipeMeasure.parse("1 jumbo", "egg").referenceGrams("egg"));
        assertNull(RecipeMeasure.parse("1 large", "eggplant").referenceGrams("eggplant"));
        assertNull(RecipeMeasure.parse("to taste", "salt"));
        assertNull(RecipeMeasure.parse("1-2 tbsp", "oil"));
        assertNull(RecipeMeasure.parse("1/0 kg", "potato"));
    }
}
