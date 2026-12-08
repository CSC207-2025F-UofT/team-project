package use_case.meal_generator.generate_meal.recipe_search;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Defines how recipe providers return search matches and recipe details. */
public interface RecipeSearchDataAccessInterface {
    /** Returns the provider name used to identify the recipe source. */
    String source();

    /**
     * Searches using normalized, non-blank food names.
     * An empty list of terms requires no search.
     *
     * @param terms non-null list with non-null terms
     * @return non-null list of matches, empty if no matches are available
     * @throws IOException when the provider request fails or the response cannot be read
     * @throws InterruptedException when the request is interrupted
     */
    List<Match> findRecipes(List<String> terms)
            throws IOException, InterruptedException;

    /**
     * Loads ingredients for a match returned by this provider.
     *
     * @param match non-null match returned by this provider
     * @return non-null list, empty if ingredient details are unavailable
     * @throws IOException when a required request fails or the response cannot be read
     * @throws InterruptedException when the request is interrupted
     */
    default List<Ingredient> loadIngredients(Match match)
            throws IOException, InterruptedException {
        return match.ingredients;
    }

    /**
     * Loads the ingredients and original cooking instructions for this match.
     *
     * @param match non-null match returned by this provider
     * @return recipe details, with an empty instruction string when unavailable
     * @throws IOException when a required request fails or the response cannot be read
     * @throws InterruptedException when the request is interrupted
     */
    default RecipeDetails loadRecipeDetails(Match match)
            throws IOException, InterruptedException {
        return new RecipeDetails(loadIngredients(match), match.instructions);
    }

    /** A provider result. Details may be included or loaded separately. */
    final class Match {
        public final String id;
        public final String title;
        public final int matchedTerms;
        public final List<String> missingNames;
        public final List<Ingredient> ingredients;
        public final String instructions;

        public Match(String id, String title, int matchedTerms,
                     List<String> missingNames, List<Ingredient> ingredients) {
            this(id, title, matchedTerms, missingNames, ingredients, "");
        }

        public Match(String id, String title, int matchedTerms,
                     List<String> missingNames, List<Ingredient> ingredients,
                     String instructions) {
            this.id = id;
            this.title = title;
            this.matchedTerms = matchedTerms;
            this.missingNames = List.copyOf(missingNames);
            this.ingredients = List.copyOf(ingredients);
            this.instructions = Objects.requireNonNullElse(instructions, "");
        }
    }

    /** Ingredient details and original cooking instructions for one recipe. */
    final class RecipeDetails {
        public final List<Ingredient> ingredients;
        public final String instructions;

        public RecipeDetails(List<Ingredient> ingredients, String instructions) {
            this.ingredients = List.copyOf(ingredients);
            this.instructions = Objects.requireNonNullElse(instructions, "");
        }
    }

    final class Ingredient {
        /** Non-null ingredient name supplied by the provider. */
        public final String name;
        /** Original amount and unit, or an empty string when unavailable. */
        public final String measure;
        /** Equivalent provider measure used for conversion, when supplied. */
        public final String conversionMeasure;
        /** Kilocalories for the original ingredient amount, or null when unavailable. */
        public final Double calories;
        public final Macros macros;

        /**
         * @param name non-null ingredient name
         * @param measure original amount and unit, or null when unavailable
         * @param calories kilocalories for this amount, or null when unavailable
         */
        public Ingredient(String name, String measure, Double calories) {
            this(name, measure, calories, Macros.UNKNOWN);
        }

        public Ingredient(String name, String measure, Double calories, Macros macros) {
            this(name, measure, measure, calories, macros);
        }

        public Ingredient(String name, String measure, String conversionMeasure, Double calories, Macros macros) {
            this.name = Objects.requireNonNull(name);
            this.measure = Objects.requireNonNullElse(measure, "");
            this.conversionMeasure = Objects.requireNonNullElse(conversionMeasure, this.measure);
            this.calories = calories;
            this.macros = Objects.requireNonNull(macros);
        }
    }

    /** Macronutrients in grams for a specified portion. Each unknown value is null. */
    final class Macros {
        public static final Macros UNKNOWN = new Macros(null, null, null);

        public final Double protein;
        public final Double carbs;
        public final Double fat;

        public Macros(Double protein, Double carbs, Double fat) {
            this.protein = validAmount(protein);
            this.carbs = validAmount(carbs);
            this.fat = validAmount(fat);
        }

        public boolean isComplete() {
            return protein != null && carbs != null && fat != null;
        }

        public Macros scale(double factor) {
            return new Macros(protein == null ? null : protein * factor,
                    carbs == null ? null : carbs * factor, fat == null ? null : fat * factor);
        }

        public Macros withFallback(Macros fallback) {
            return new Macros(protein == null ? fallback.protein : protein,
                    carbs == null ? fallback.carbs : carbs, fat == null ? fallback.fat : fat);
        }

        /** Combines amounts without treating an unknown contribution as zero. */
        public Macros plus(Macros other) {
            return new Macros(sum(protein, other.protein), sum(carbs, other.carbs), sum(fat, other.fat));
        }

        private static Double sum(Double first, Double second) {
            return first == null || second == null ? null : first + second;
        }

        private static Double validAmount(Double value) {
            return value != null && Double.isFinite(value) && value >= 0 ? value : null;
        }
    }

    /** Looks up temporary per-100-gram nutrition for a recipe ingredient. */
    @FunctionalInterface
    interface NutritionLookup {
        List<IngredientNutrition> searchNutrition(String ingredient) throws IOException, InterruptedException;
    }

    /** A provider lookup result kept only for the current recipe search. */
    final class IngredientNutrition {
        public final String name;
        public final Double calories;
        public final Macros macros;

        public IngredientNutrition(String name, double calories, Macros macros) {
            this(name, Double.valueOf(calories), macros);
        }

        public IngredientNutrition(String name, Double calories, Macros macros) {
            this.name = Objects.requireNonNull(name);
            this.calories = Macros.validAmount(calories);
            this.macros = Objects.requireNonNull(macros);
        }
    }

    /** Supplies conversions and estimates for recipe amounts that cannot be resolved locally. */
    interface PortionDataAccess {
        /**
         * Converts a finite positive amount in the given unit to grams.
         *
         * @param name non-null ingredient name
         * @param amount amount to convert
         * @param unit original unit, with null or blank interpreted as pieces
         * @return finite positive weight in grams
         * @throws IOException if the amount is invalid, the conversion is unavailable,
         *                     or the request fails
         * @throws InterruptedException if the request is interrupted
         */
        double toGrams(String name, double amount, String unit)
                throws IOException, InterruptedException;

        /**
         * Estimates the original measures in the supplied ingredient lines.
         *
         * @param ingredientLines non-null list of non-null ingredient descriptions
         * @return non-null map keyed by original line, empty if no estimates are available
         * @throws IOException if the provider request or response fails
         * @throws InterruptedException if the request is interrupted
         */
        Map<String, Estimate> estimatePortions(List<String> ingredientLines)
                throws IOException, InterruptedException;

        final class Estimate {
            /** Positive weight for the whole amount described by the ingredient line, in grams. */
            public final double grams;
            /** Kilocalories for that weight, or null when unavailable. */
            public final Double calories;
            public final Macros macros;

            public Estimate(double grams, Double calories) {
                this(grams, calories, Macros.UNKNOWN);
            }

            public Estimate(double grams, Double calories, Macros macros) {
                this.grams = grams;
                this.calories = calories;
                this.macros = Objects.requireNonNull(macros);
            }
        }
    }
}
