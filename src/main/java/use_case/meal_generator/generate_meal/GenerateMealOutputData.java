package use_case.meal_generator.generate_meal;

import java.util.List;
import java.util.Objects;

/** Carries recipe portions and missing ingredients. Total calories are null when scaling is unavailable. */
public final class GenerateMealOutputData {
    public final String source;
    public final String title;
    public final List<String> missingIngredientNames;
    public final List<Row> rows;
    public final Double calories;

    private GenerateMealOutputData(String source, String title, List<String> missingIngredientNames,
                                   List<Row> rows, Double calories) {
        this.source = Objects.requireNonNull(source);
        this.title = Objects.requireNonNull(title);
        this.missingIngredientNames = List.copyOf(missingIngredientNames);
        this.rows = List.copyOf(rows);
        this.calories = calories;
    }

    public static GenerateMealOutputData forRecipe(String source, String title, List<String> missingIngredientNames,
                                                   List<Row> rows, Double calories) {
        return new GenerateMealOutputData(source, title, missingIngredientNames, rows, calories);
    }

    /** Snapshot of Food Bank choices, delivered separately from a generated recipe. */
    public static final class IngredientChoices {
        private final List<Option> options;

        public IngredientChoices(List<Option> options) {
            this.options = List.copyOf(options);
        }

        public List<Option> getOptions() {
            return options;
        }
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

    /** Holds a Food Bank item's ID, name, and calories per 100 grams for the ingredient picker. */
    public static final class Option {
        private final String foodId;
        private final String name;
        private final double caloriesPer100g;

        public Option(String foodId, String name, double caloriesPer100g) {
            this.foodId = foodId;
            this.name = name;
            this.caloriesPer100g = caloriesPer100g;
        }

        public String getFoodId() {
            return foodId;
        }

        public String getName() {
            return name;
        }

        public double getCaloriesPer100g() {
            return caloriesPer100g;
        }
    }
}
