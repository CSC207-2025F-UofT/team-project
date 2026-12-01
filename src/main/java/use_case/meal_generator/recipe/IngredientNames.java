package use_case.meal_generator.recipe;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Normalizes food names so Food Bank items and external recipe ingredients can be matched consistently. */
final class IngredientNames {
    private IngredientNames() {
    }

    private static final Map<String, String> INGREDIENT_ALIASES = Map.ofEntries(
            Map.entry("eggs", "egg"),
            Map.entry("large egg", "egg"),
            Map.entry("large eggs", "egg"),
            Map.entry("whole egg", "egg"),
            Map.entry("egg whole raw fresh", "egg"),

            Map.entry("tomatoes", "tomato"),
            Map.entry("tomato raw", "tomato"),
            Map.entry("tomatoes raw", "tomato"),
            Map.entry("roma tomato", "tomato"),
            Map.entry("roma tomatoes", "tomato"),
            Map.entry("plum tomato", "tomato"),
            Map.entry("plum tomatoes", "tomato"),

            Map.entry("chicken breasts", "chicken breast"),
            Map.entry("chicken breast raw", "chicken breast"),
            Map.entry("chicken breasts raw", "chicken breast"),
            Map.entry("chicken broilers or fryers breast meat only raw", "chicken breast")
    );

    static String ingredientKey(String value) {
        String name = value.toLowerCase(Locale.ROOT)
                .replaceAll("[,_-]+", " ")
                .replaceAll("\\s+", " ")
                .strip();
        if (name.matches("fish salmon(?: [a-z]+)* raw")) {
            return "salmon";
        }
        if (name.matches("eggs?(?: [a-z0-9]+)* egg whole(?: raw(?: fresh)?)?")) {
            return "egg";
        }
        return INGREDIENT_ALIASES.getOrDefault(name, name);
    }

    // Use the base ingredient name for searches when the saved name contains qualifiers.
    static String selectedIngredientKey(String foodName) {
        String key = ingredientKey(foodName);

        if (foodName.contains(",")) {
            String firstPart = foodName.substring(0, foodName.indexOf(',')).strip();
            if (key.equals(foodName.toLowerCase(Locale.ROOT)
                    .replaceAll("[,_-]+", " ")
                    .replaceAll("\\s+", " ")
                    .strip())) {
                return ingredientKey(firstPart);
            }
        }
        return key;
    }

    static String matchingIngredientKey(
            String recipeIngredient, Set<String> selectedTerms) {
        String recipeKey = ingredientKey(recipeIngredient);
        if (selectedTerms.contains(recipeKey)) {
            return recipeKey;
        }

        String ingredientWords = " " + recipeKey + " ";
        for (String selectedKey : selectedTerms) {
            if (ingredientWords.contains(" " + selectedKey + " ")) {
                return selectedKey;
            }
        }
        return recipeKey;
    }

}
