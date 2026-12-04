package use_case.meal_generator.search_recipe;

import java.util.List;
import java.util.Objects;

/** Carries recipe portions and missing ingredients. Total calories are null when scaling is unavailable. */
public final class SearchRecipeOutputData {
    public final String source;
    public final String title;
    public final List<String> missingIngredientNames;
    public final List<Row> rows;
    public final Double calories;

    public SearchRecipeOutputData(String source, String title, List<String> missingIngredientNames,
                                   List<Row> rows, Double calories) {
        this.source = source;
        this.title = title;
        this.missingIngredientNames = List.copyOf(missingIngredientNames);
        this.rows = List.copyOf(rows);
        this.calories = calories;
    }

    public static final class Row {
        public final String ingredient;
        public final Double grams;
        public final Double calories;
        public final String originalMeasure;

        public Row(String ingredient, Double grams, Double calories, String originalMeasure) {
            this.ingredient = Objects.requireNonNull(ingredient);
            this.grams = grams;
            this.calories = calories;
            this.originalMeasure = Objects.requireNonNullElse(originalMeasure, "");
        }
    }
}
