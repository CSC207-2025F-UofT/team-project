package use_case.meal_generator.search_recipe;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Defines how recipe providers return search matches and ingredient details. */
public interface SearchRecipeDataAccessInterface {
    /** Returns the provider name used to identify the recipe source. */
    String source();

    /**
     * Searches using normalized, non-blank food names. An empty list of terms requires no search.
     *
     * @param terms non-null list with non-null terms
     * @return non-null list of matches, empty if no matches are available
     * @throws IOException when the provider request fails or the response cannot be read
     * @throws InterruptedException when the request is interrupted
     */
    List<Match> findRecipes(List<String> terms)
            throws IOException, InterruptedException;

    /**
     * Loads ingredient details for a match returned by this same provider.
     * Providers may attach details to the match during search or retrieve them here.
     *
     * @param match non-null match returned by this provider
     * @return non-null list, empty if ingredient details are unavailable
     * @throws IOException when a required provider request fails or the response cannot be read
     * @throws InterruptedException when the request is interrupted
     */
    default List<Ingredient> loadIngredients(Match match)
            throws IOException, InterruptedException {
        return match.ingredients;
    }

    /** A provider result. An empty ingredient list may indicate that details still need to be loaded. */
    final class Match {
        public final String id;
        public final String title;
        public final int matchedTerms;
        public final List<String> missingNames;
        public final List<Ingredient> ingredients;

        public Match(String id, String title, int matchedTerms, List<String> missingNames,
                     List<Ingredient> ingredients) {
            this.id = id;
            this.title = title;
            this.matchedTerms = matchedTerms;
            this.missingNames = List.copyOf(missingNames);
            this.ingredients = List.copyOf(ingredients);
        }
    }

    final class Ingredient {
        /** Name supplied by the provider. Ingredient details always have a non-null name. */
        public final String name;
        /** Non-null amount and unit for the original recipe, empty when unavailable. */
        public final String measure;
        /** Kilocalories for this ingredient amount in the whole original recipe, or null if unavailable. */
        public final Double calories;

        /**
         * @param name non-null ingredient name
         * @param measure original amount and unit, or null when unavailable
         * @param calories kilocalories for this amount, or null when unavailable
         */
        public Ingredient(String name, String measure, Double calories) {
            this.name = Objects.requireNonNull(name);
            this.measure = Objects.requireNonNullElse(measure, "");
            this.calories = calories;
        }
    }

    /** Supplies conversions and estimates for recipe amounts that cannot be resolved locally. */
    interface PortionDataAccess {
        /**
         * Converts a finite positive amount in the given unit to grams.
         *
         * @param name non-null ingredient name
         * @param amount amount to convert
         * @param unit original unit, with null or blank meaning one piece as the unit
         * @return finite positive weight in grams
         * @throws IOException if the amount is invalid, the conversion is unavailable, or the request fails
         * @throws InterruptedException if the request is interrupted
         */
        double toGrams(String name, double amount, String unit) throws IOException, InterruptedException;

        /**
         * Estimates the original measures in the supplied ingredient lines.
         *
         * @param ingredientLines non-null list of non-null measurement and ingredient descriptions
         * @return non-null map keyed by original line, empty if no estimates are available
         * @throws IOException if the provider request or response fails
         * @throws InterruptedException if the request is interrupted
         */
        Map<String, Estimate> estimatePortions(List<String> ingredientLines) throws IOException, InterruptedException;

        final class Estimate {
            /** Positive weight for the whole amount described by the ingredient line, in grams. */
            public final double grams;
            /** Kilocalories for that weight, or null when unavailable. */
            public final Double calories;

            public Estimate(double grams, Double calories) {
                this.grams = grams;
                this.calories = calories;
            }
        }
    }
}
