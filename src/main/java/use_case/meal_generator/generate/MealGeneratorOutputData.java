package use_case.meal_generator.generate;

import java.util.List;

/** Carries recipe portions and missing ingredients. Total calories are null when scaling is unavailable. */
public final class MealGeneratorOutputData {
    public final String source;
    public final String title;
    public final List<String> missingIngredientNames;
    public final List<Row> rows;
    public final Double calories;

    public MealGeneratorOutputData(String source, String title, List<String> missingIngredientNames,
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
            this.ingredient = ingredient;
            this.grams = grams;
            this.calories = calories;
            this.originalMeasure = originalMeasure;
        }
    }
}
