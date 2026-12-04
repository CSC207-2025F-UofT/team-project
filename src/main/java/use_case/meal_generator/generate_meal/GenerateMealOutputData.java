package use_case.meal_generator.generate_meal;

import java.util.List;

/** Carries recipe portions and missing ingredients. Total calories are null when scaling is unavailable. */
public final class GenerateMealOutputData {
    public final String source;
    public final String title;
    public final List<String> missingIngredientNames;
    public final List<Row> rows;
    public final Double calories;
    private final List<Option> options;

    private GenerateMealOutputData(String source, String title, List<String> missingIngredientNames,
                                   List<Row> rows, Double calories, List<Option> options) {
        this.source = source;
        this.title = title;
        this.missingIngredientNames = List.copyOf(missingIngredientNames);
        this.rows = List.copyOf(rows);
        this.calories = calories;
        this.options = List.copyOf(options);
    }

    public static GenerateMealOutputData forOptions(List<Option> options) {
        return new GenerateMealOutputData(null, null, List.of(), List.of(), null, options);
    }

    public static GenerateMealOutputData forRecipe(String source, String title, List<String> missingIngredientNames,
                                                   List<Row> rows, Double calories) {
        return new GenerateMealOutputData(source, title, missingIngredientNames, rows, calories, List.of());
    }

    public List<Option> getOptions() {
        return options;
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
