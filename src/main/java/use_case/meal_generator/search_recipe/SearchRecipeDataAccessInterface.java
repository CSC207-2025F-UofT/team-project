package use_case.meal_generator.search_recipe;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/** Defines how recipe providers return search matches and ingredient details. */
public interface SearchRecipeDataAccessInterface {
    String source();

    /** Returns a non-null list, empty when no matches are found. */
    List<Match> findRecipes(List<String> terms)
            throws IOException, InterruptedException;

    default List<Ingredient> loadIngredients(Match match)
            throws IOException, InterruptedException {
        return match.ingredients;
    }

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
        public final String name;
        public final String measure;
        public final Double calories;

        public Ingredient(String name, String measure, Double calories) {
            this.name = name;
            this.measure = measure;
            this.calories = calories;
        }
    }

    /** Defines external services for converting portions to grams and estimating nutrition. */
    interface PortionDataAccess {
        /** Converts the given amount to grams. */
        double toGrams(String name, double amount, String unit)
                throws IOException, InterruptedException;

        Map<String, Estimate> estimatePortions(List<String> ingredientLines)
                throws IOException, InterruptedException;

        final class Estimate {
            public final double grams;
            public final Double calories;

            public Estimate(double grams, Double calories) {
                this.grams = grams;
                this.calories = calories;
            }
        }
    }
}
