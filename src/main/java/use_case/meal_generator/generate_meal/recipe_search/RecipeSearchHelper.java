package use_case.meal_generator.generate_meal.recipe_search;

import entity.FoodItem;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchDataAccessInterface.IngredientNutrition;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchDataAccessInterface.NutritionLookup;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchDataAccessInterface.PortionDataAccess;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchDataAccessInterface.RecipeDetails;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchOutputData.Recipe;
import use_case.meal_generator.generate_meal.recipe_search.RecipeIngredientResolver.MeasuredIngredient;

/** Coordinates recipe providers, ranks their matches, and asks the scaler to calculate portions. */
public final class RecipeSearchHelper implements RecipeSearchInterface {
    private static final Logger LOGGER = Logger.getLogger(RecipeSearchHelper.class.getName());
    private final List<RecipeSearchDataAccessInterface> gateways;
    private final RecipeIngredientResolver resolver;

    public RecipeSearchHelper(List<RecipeSearchDataAccessInterface> gateways, PortionDataAccess portionGateway) {
        this(gateways, portionGateway, null);
    }

    public RecipeSearchHelper(List<RecipeSearchDataAccessInterface> gateways, PortionDataAccess portionGateway,
                                  NutritionLookup nutritionGateway) {
        this.gateways = List.copyOf(gateways);
        this.resolver = new RecipeIngredientResolver(portionGateway, nutritionGateway);
    }

    @Override
    public RecipeSearchOutputData search(RecipeSearchInputData inputData) throws IOException, InterruptedException {
        return search(inputData.getFoods(), inputData.getAvailableFoods(), inputData.getTargetCalories());
    }

    private RecipeSearchOutputData search(List<FoodItem> foods, List<FoodItem> availableFoods, double targetCalories)
            throws IOException, InterruptedException {
        Map<String, List<FoodItem>> selectedByTerm = indexFoods(foods);
        Map<String, List<FoodItem>> availableByTerm = indexFoods(availableFoods);
        Map<String, Optional<IngredientNutrition>> nutritionCache = new LinkedHashMap<>();
        List<String> terms = List.copyOf(selectedByTerm.keySet());
        // Start provider searches in parallel so each can run independently.
        List<CompletableFuture<List<RecipeSearchDataAccessInterface.Match>>> searches = new ArrayList<>();
        for (RecipeSearchDataAccessInterface gateway : gateways) {
            searches.add(searchAsync(gateway, terms));
        }

        List<RankedMatch> candidates = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        for (int priority = 0; priority < searches.size(); priority++) {
            RecipeSearchDataAccessInterface gateway = gateways.get(priority);
            try {
                for (RecipeSearchDataAccessInterface.Match match : searches.get(priority).get()) {
                    RankedMatch ranked = new RankedMatch(gateway, match, priority, selectedByTerm);
                    if (match.ingredients.isEmpty() || ranked.used > 0) {
                        candidates.add(ranked);
                    }
                }
            } catch (ExecutionException exception) {
                errors.add(gateway.source() + " search failed.");
                LOGGER.log(Level.FINE, "Recipe search failed for " + gateway.source(), exception.getCause());
            }
        }
        if (candidates.isEmpty()) {
            String details = errors.isEmpty() ? "" : " " + String.join(" ", errors);
            throw new IOException("No recipes found for your selected foods." + details);
        }
        // Prefer a full match from the first provider, then rank by overlap, provider order, and missing items.
        candidates.sort(Comparator
                .comparing((RankedMatch recipe) -> !(recipe.priority == 0 && recipe.used == terms.size()))
                .thenComparing(Comparator.comparingInt((RankedMatch recipe) -> recipe.used).reversed())
                .thenComparingInt(recipe -> recipe.priority)
                .thenComparingInt(recipe -> recipe.missingCount));

        List<Recipe> scaledRecipes = new ArrayList<>();
        List<Recipe> originalRecipes = new ArrayList<>();
        for (RankedMatch candidate : candidates) {
            try {
                RecipeDetails details = candidate.gateway.loadRecipeDetails(candidate.match);
                if (details.ingredients.isEmpty()
                        || countMatches(details.ingredients, selectedByTerm.keySet()) == 0) {
                    continue;
                }
                List<MeasuredIngredient> ingredients = new ArrayList<>();
                for (RecipeSearchDataAccessInterface.Ingredient detail : details.ingredients) {
                    FoodItem selectedFood = selectedFood(detail.name, selectedByTerm);
                    if (selectedFood == null) {
                        selectedFood = selectedFood(detail.name, availableByTerm);
                    }
                    ingredients.add(new MeasuredIngredient(detail, selectedFood));
                }
                Recipe recipe = resolver.resolve(candidate.gateway.source(), candidate.match.title,
                        ingredients, targetCalories, details.instructions, nutritionCache);
                if (recipe.calories == null || !recipe.mainIngredients.macros.isComplete()) {
                    if (originalRecipes.size() < RecipeSearchOutputData.MAX_CANDIDATES) {
                        originalRecipes.add(recipe);
                    }
                } else {
                    scaledRecipes.add(recipe);
                    if (scaledRecipes.size() == RecipeSearchOutputData.MAX_CANDIDATES) {
                        return new RecipeSearchOutputData(scaledRecipes);
                    }
                }
            } catch (IOException exception) {
                LOGGER.log(Level.FINE, "Could not load recipe from " + candidate.gateway.source(), exception);
            }
        }
        int remaining = RecipeSearchOutputData.MAX_CANDIDATES - scaledRecipes.size();
        scaledRecipes.addAll(originalRecipes.subList(0, Math.min(remaining, originalRecipes.size())));
        if (scaledRecipes.isEmpty()) {
            throw new IOException("Found recipes, but could not load matching ingredients.");
        }
        return new RecipeSearchOutputData(scaledRecipes);
    }

    private static CompletableFuture<List<RecipeSearchDataAccessInterface.Match>> searchAsync(
            RecipeSearchDataAccessInterface gateway, List<String> terms) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return gateway.findRecipes(terms);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new CompletionException(exception);
            } catch (IOException exception) {
                throw new CompletionException(exception);
            }
        }).orTimeout(12, TimeUnit.SECONDS);
    }

    private static int countMatches(List<RecipeSearchDataAccessInterface.Ingredient> ingredients, Set<String> selectedTerms) {
        Set<String> matched = new LinkedHashSet<>();
        for (RecipeSearchDataAccessInterface.Ingredient ingredient : ingredients) {
            String key = IngredientNames.matchingIngredientKey(ingredient.name, selectedTerms);
            if (selectedTerms.contains(key)) {
                matched.add(key);
            }
        }
        return matched.size();
    }

    private static Map<String, List<FoodItem>> indexFoods(List<FoodItem> foods) {
        Map<String, List<FoodItem>> byTerm = new LinkedHashMap<>();
        for (FoodItem food : foods) {
            byTerm.computeIfAbsent(IngredientNames.selectedIngredientKey(food.getName()),
                    ignored -> new ArrayList<>()).add(food);
        }
        return byTerm;
    }

    private static FoodItem selectedFood(String name, Map<String, List<FoodItem>> selectedByTerm) {
        String key = IngredientNames.ingredientKey(name);
        for (List<FoodItem> options : selectedByTerm.values()) {
            for (FoodItem option : options) {
                if (IngredientNames.ingredientKey(option.getName()).equals(key)) {
                    return option;
                }
            }
        }
        List<FoodItem> options = selectedByTerm.getOrDefault(key, List.of());
        return options.size() == 1 ? options.get(0) : null;
    }

    private static final class RankedMatch {
        final RecipeSearchDataAccessInterface gateway;
        final RecipeSearchDataAccessInterface.Match match;
        final int priority;
        final int used;
        final int missingCount;

        RankedMatch(RecipeSearchDataAccessInterface gateway, RecipeSearchDataAccessInterface.Match match, int priority,
                    Map<String, List<FoodItem>> selectedByTerm) {
            this.gateway = gateway;
            this.match = match;
            this.priority = priority;
            if (match.ingredients.isEmpty()) {
                used = match.matchedTerms;
                missingCount = match.missingNames.size();
            } else {
                used = countMatches(match.ingredients, selectedByTerm.keySet());
                missingCount = (int) match.ingredients.stream()
                        .filter(ingredient -> selectedFood(ingredient.name, selectedByTerm) == null)
                        .count();
            }
        }
    }


    /** Normalizes food names so Food Bank items and external recipe ingredients can be matched consistently. */
    static final class IngredientNames {
        private IngredientNames() {
        }

        private static final Map<String, String> INGREDIENT_ALIASES = Map.ofEntries(
                Map.entry("aubergine", "eggplant"),
                Map.entry("aubergines", "eggplant"),
                Map.entry("eggplants", "eggplant"),
                Map.entry("potatoes", "potato"),
                Map.entry("oil olive salad or cooking", "olive oil"),
                Map.entry("oil olive", "olive oil"),
                Map.entry("eggs", "egg"),
                Map.entry("large egg", "egg"),
                Map.entry("large eggs", "egg"),
                Map.entry("whole egg", "egg"),
                Map.entry("egg whole raw fresh", "egg"),

                Map.entry("tomatoes", "tomato"),
                Map.entry("tomato raw", "tomato"),
                Map.entry("tomatoes raw", "tomato"),
                Map.entry("roma tomato", "tomato"),
                Map.entry("roma tomatoes", "tomato"),
                Map.entry("plum tomato", "tomato"),
                Map.entry("plum tomatoes", "tomato"),

                Map.entry("chicken breasts", "chicken breast"),
                Map.entry("chicken breast raw", "chicken breast"),
                Map.entry("chicken breasts raw", "chicken breast"),
                Map.entry("chicken broilers or fryers breast meat only raw", "chicken breast")
        );

        static String ingredientKey(String value) {
            String name = value.toLowerCase(Locale.ROOT)
                    .replaceAll("[,_-]+", " ")
                    .replaceAll("\\s+", " ")
                    .strip();
            if (name.matches("fish salmon(?: [a-z]+)* raw")) {
                return "salmon";
            }
            if (name.matches("eggs?(?: [a-z0-9]+)* egg whole(?: raw(?: fresh)?)?")) {
                return "egg";
            }
            return INGREDIENT_ALIASES.getOrDefault(name, name);
        }

        // Use the base ingredient name for searches when the saved name contains qualifiers.
        static String selectedIngredientKey(String foodName) {
            String key = ingredientKey(foodName);

            if (foodName.contains(",")) {
                String firstPart = foodName.substring(0, foodName.indexOf(',')).strip();
                if (key.equals(foodName.toLowerCase(Locale.ROOT)
                        .replaceAll("[,_-]+", " ")
                        .replaceAll("\\s+", " ")
                        .strip())) {
                    return ingredientKey(firstPart);
                }
            }
            return key;
        }

        static String matchingIngredientKey(
                String recipeIngredient, Set<String> selectedTerms) {
            String recipeKey = ingredientKey(recipeIngredient);
            if (selectedTerms.contains(recipeKey)) {
                return recipeKey;
            }

            String ingredientWords = " " + recipeKey + " ";
            for (String selectedKey : selectedTerms) {
                if (ingredientWords.contains(" " + selectedKey + " ")) {
                    return selectedKey;
                }
            }
            return recipeKey;
        }

    }
}
