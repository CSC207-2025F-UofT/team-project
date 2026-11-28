package use_case.meal_generator;

import java.io.IOException;
import java.util.List;

public interface RecipeGateway {
    String source();

    List<Match> findRecipes(List<String> terms, RecipeCuisine cuisine)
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
}
