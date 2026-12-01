package use_case.meal_generator.recipe;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/** Defines external services for converting portions to grams and estimating nutrition. */
public interface RecipePortionDataAccessInterface {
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
