package use_case.meal_generator.generate_meal.recipe_search;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.Objects;
import java.util.stream.Collectors;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchDataAccessInterface.Macros;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchHelper.IngredientNames;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchOutputData.MainIngredients;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchOutputData.Recipe;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchOutputData.Row;

/** The original portion and nutrition references for a recipe, independent of its adjusted serving. */
public final class RecipeNutrition {
    // Historical seasoning rule, used here only to qualify an estimate after skipping.
    private static final Set<String> SUPPLEMENTARY = Set.of("water", "oil", "salt", "pepper",
            "black pepper", "seasoning", "spices", "sugar", "honey", "mint", "fresh mint", "lime", "lime juice", "sake");

    public enum WeightSource { DIRECT, PROVIDER_ESTIMATE, LOCAL_ESTIMATE, USER_PROVIDED, UNRESOLVED }

    public static final class Ingredient {
        public final String name;
        public final String measure;
        public final Double grams;
        public final WeightSource weightSource;
        public final Double caloriesPer100g;
        public final Macros macrosPer100g;
        public final boolean manualNutrition;
        private final Double knownPortionCalories;
        private final Macros knownPortionMacros;

        Ingredient(String name, String measure, Double grams, WeightSource weightSource,
                   Double caloriesPer100g, Macros macrosPer100g, boolean manualNutrition,
                   Double knownPortionCalories, Macros knownPortionMacros) {
            this.name = name;
            this.measure = measure;
            this.grams = grams;
            this.weightSource = weightSource;
            this.caloriesPer100g = caloriesPer100g;
            this.macrosPer100g = macrosPer100g;
            this.manualNutrition = manualNutrition;
            this.knownPortionCalories = knownPortionCalories;
            this.knownPortionMacros = knownPortionMacros;
        }

        private Row portion(double factor) {
            if (grams == null) {
                return new Row(name, null, knownPortionCalories, measure, knownPortionMacros);
            }
            double weight = grams * factor;
            double servings = weight / 100;
            return new Row(name, positive(weight) ? weight : null,
                    caloriesPer100g == null ? null : validTotal(caloriesPer100g * servings),
                    measure, macrosPer100g.scale(servings));
        }

        public boolean nutritionComplete() {
            return caloriesPer100g != null && macrosPer100g.isComplete();
        }
    }

    final String source;
    final String title;
    final String instructions;
    final double target;
    public final List<Ingredient> ingredients;
    private final Set<Integer> skippedRows;

    RecipeNutrition(String source, String title, String instructions, double target,
                    List<Ingredient> ingredients) {
        this(source, title, instructions, target, ingredients, Set.of());
    }

    private RecipeNutrition(String source, String title, String instructions, double target,
                            List<Ingredient> ingredients, Set<Integer> skippedRows) {
        this.source = source;
        this.title = title;
        this.instructions = instructions;
        this.target = target;
        this.ingredients = List.copyOf(ingredients);
        this.skippedRows = Set.copyOf(skippedRows);
    }

    public boolean isSkipped(int row) {
        return skippedRows.contains(row);
    }

    public boolean hasSkippedIngredients() {
        return !skippedRows.isEmpty();
    }

    public boolean canSkipMissingWeights() {
        return IntStream.range(0, ingredients.size())
                .anyMatch(row -> ingredients.get(row).grams == null && !isSkipped(row));
    }

    public List<String> skippedIngredientNames() {
        return IntStream.range(0, ingredients.size()).filter(this::isSkipped)
                .mapToObj(row -> ingredients.get(row).name).distinct().collect(Collectors.toList());
    }

    public Recipe skipMissingWeights() {
        Set<Integer> skipped = new HashSet<>(skippedRows);
        for (int row = 0; row < ingredients.size(); row++) {
            if (ingredients.get(row).grams == null) {
                skipped.add(row);
            }
        }
        return new RecipeNutrition(source, title, instructions, target, ingredients, skipped).calculate();
    }

    /** A row index identifies the original ingredient, even when recipe names repeat. */
    public Recipe correct(int row, Double grams, Double calories, Double protein, Double carbs, Double fat) {
        if (row < 0 || row >= ingredients.size() || (grams != null && !positive(grams))
                || !validInput(calories) || !validInput(protein) || !validInput(carbs) || !validInput(fat)) {
            throw new IllegalArgumentException("Enter a positive weight and nonnegative nutrition values, or leave unknown fields blank.");
        }
        Ingredient previous = ingredients.get(row);
        WeightSource weightSource = grams == null ? WeightSource.UNRESOLVED
                : Objects.equals(grams, previous.grams) ? previous.weightSource : WeightSource.USER_PROVIDED;
        boolean manualNutrition = previous.manualNutrition || !Objects.equals(calories, previous.caloriesPer100g)
                || !Objects.equals(protein, previous.macrosPer100g.protein)
                || !Objects.equals(carbs, previous.macrosPer100g.carbs)
                || !Objects.equals(fat, previous.macrosPer100g.fat);
        Macros macros = new Macros(protein, carbs, fat);
        // With a weight for the original portion, retained provider values now have a per-100 g basis.
        if (previous.grams == null && grams != null) {
            if (calories == null && previous.knownPortionCalories != null) {
                calories = validTotal(previous.knownPortionCalories * (100 / grams));
            }
            macros = macros.withFallback(previous.knownPortionMacros.scale(100 / grams));
        }
        List<Ingredient> corrected = new ArrayList<>(ingredients);
        corrected.set(row, new Ingredient(previous.name, previous.measure, grams, weightSource, calories,
                macros, manualNutrition, grams == null ? previous.knownPortionCalories : null,
                grams == null ? previous.knownPortionMacros : Macros.UNKNOWN));
        Set<Integer> skipped = new HashSet<>(skippedRows);
        if (grams != null) {
            skipped.remove(row);
        }
        return new RecipeNutrition(source, title, instructions, target, corrected, skipped).calculate();
    }

    Recipe calculate() {
        List<Row> originalRows = portionRows(1);
        MainIngredients original = portions(originalRows);
        MainIngredients adjusted = null;
        List<Row> displayedRows = originalRows;
        String scalingIssue = skipScalingIssue(original);
        if (scalingIssue.isEmpty() && original.validRange && original.grams != null
                && original.calories != null && positive(original.calories)) {
            double factor = target / original.calories;
            if (positive(factor)) {
                List<Row> candidateRows = portionRows(factor);
                MainIngredients candidate = portions(candidateRows);
                if (candidate.validRange && candidate.grams != null
                        && candidate.calories != null && positive(candidate.calories)) {
                    adjusted = candidate;
                    displayedRows = candidateRows;
                }
            }
        }
        if (adjusted == null && hasSkippedIngredients() && scalingIssue.isEmpty()) {
            scalingIssue = "Check the included weights and calories to estimate a serving.";
        }
        List<String> missing = ingredients.stream()
                .filter(ingredient -> ingredient.grams == null || !ingredient.nutritionComplete())
                .map(ingredient -> ingredient.name)
                .distinct()
                .collect(Collectors.toList());
        MainIngredients displayed = adjusted == null ? original : adjusted;
        return new Recipe(source, title, missing, displayedRows, adjusted == null ? null : adjusted.calories,
                instructions, displayed, original, this, scalingIssue);
    }

    private String skipScalingIssue(MainIngredients original) {
        if (!hasSkippedIngredients()) {
            return "";
        }
        boolean hasMainEnergy = original.rows.stream().anyMatch(row -> isMainIngredient(row.ingredient)
                && row.grams != null && positive(row.grams) && row.calories != null && positive(row.calories));
        if (!hasMainEnergy) {
            String missingMainCalories = original.rows.stream()
                    .filter(row -> isMainIngredient(row.ingredient) && row.grams != null && row.calories == null)
                    .map(row -> row.ingredient).distinct().collect(Collectors.joining(", "));
            if (!missingMainCalories.isEmpty()) {
                return "Enter calories for " + missingMainCalories + ".";
            }
            List<String> mainNames = skippedIngredientNames().stream().filter(RecipeNutrition::isMainIngredient)
                    .collect(Collectors.toList());
            if (!mainNames.isEmpty()) {
                return "Enter an original weight for a main ingredient such as " + String.join(" or ", mainNames) + ".";
            }
            return "Enter a main ingredient weight and calories to estimate a serving.";
        }
        String missingCalories = original.rows.stream().filter(row -> row.calories == null)
                .map(row -> row.ingredient).distinct().collect(Collectors.joining(", "));
        return missingCalories.isEmpty() ? "" : "Enter calories for " + missingCalories + ".";
    }

    private static boolean isMainIngredient(String name) {
        String key = IngredientNames.ingredientKey(name);
        return !SUPPLEMENTARY.contains(key) && !key.endsWith(" water") && !key.endsWith(" oil")
                && !key.endsWith(" sauce") && !key.endsWith(" vinegar");
    }

    private List<Row> portionRows(double factor) {
        return IntStream.range(0, ingredients.size()).mapToObj(index -> {
            Ingredient ingredient = ingredients.get(index);
            return isSkipped(index) ? new Row(ingredient.name, null, null, ingredient.measure)
                    : ingredient.portion(factor);
        }).collect(Collectors.toList());
    }

    private MainIngredients portions(List<Row> displayedRows) {
        List<Row> rows = new ArrayList<>();
        Double grams = 0.0;
        Double calories = 0.0;
        Macros macros = new Macros(0.0, 0.0, 0.0);
        boolean validRange = true;
        for (int index = 0; index < ingredients.size(); index++) {
            if (isSkipped(index)) {
                continue;
            }
            Ingredient ingredient = ingredients.get(index);
            Row row = displayedRows.get(index);
            rows.add(row);
            if (ingredient.grams != null) {
                validRange &= row.grams != null
                        && (ingredient.caloriesPer100g == null || row.calories != null)
                        && (ingredient.macrosPer100g.protein == null || row.macros.protein != null)
                        && (ingredient.macrosPer100g.carbs == null || row.macros.carbs != null)
                        && (ingredient.macrosPer100g.fat == null || row.macros.fat != null);
            }
            grams = sum(grams, row.grams);
            calories = sum(calories, row.calories);
            macros = macros.plus(row.macros);
        }
        return new MainIngredients(rows, grams, calories, macros, validRange);
    }

    private static Double sum(Double first, Double second) {
        return first == null || second == null ? null : validTotal(first + second);
    }

    private static Double validTotal(double value) {
        return Double.isFinite(value) && value >= 0 ? value : null;
    }

    private static boolean validInput(Double value) {
        return value == null || validTotal(value) != null;
    }

    static boolean positive(double value) {
        return Double.isFinite(value) && value > 0;
    }
}
