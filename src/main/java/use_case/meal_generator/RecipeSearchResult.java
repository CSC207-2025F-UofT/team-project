package use_case.meal_generator;

import java.util.List;

public final class RecipeSearchResult {
    public final String source;
    public final String title;
    public final boolean missingIngredients;
    public final List<String> missingIngredientNames;
    public final List<Row> rows;
    public final Double calories;
    public final boolean mainIngredientsOnly;

    RecipeSearchResult(String source, String title, List<String> missingIngredientNames,
                       List<Row> rows, Double calories, boolean mainIngredientsOnly) {
        this.source = source;
        this.title = title;
        this.missingIngredientNames = List.copyOf(missingIngredientNames);
        this.missingIngredients = !this.missingIngredientNames.isEmpty();
        this.rows = List.copyOf(rows);
        this.calories = calories;
        this.mainIngredientsOnly = mainIngredientsOnly;
    }

    public static final class Row {
        public final String ingredient;
        public final Double grams;
        public final Double calories;
        public final String originalMeasure;

        Row(String ingredient, Double grams, Double calories, String originalMeasure) {
            this.ingredient = ingredient;
            this.grams = grams;
            this.calories = calories;
            this.originalMeasure = originalMeasure;
        }
    }
}
