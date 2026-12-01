package use_case.meal_generator.recipe;

import entity.FoodItem;
import use_case.meal_generator.generate.MealGeneratorOutputData;
import use_case.meal_generator.RecipeCuisine;
import use_case.meal_generator.RecipeSearch;
import use_case.meal_generator.recipe.RecipeScaler.MeasuredIngredient;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import static use_case.meal_generator.recipe.IngredientNames.ingredientKey;
import static use_case.meal_generator.recipe.IngredientNames.matchingIngredientKey;
import static use_case.meal_generator.recipe.IngredientNames.selectedIngredientKey;

/** Coordinates recipe providers, ranks their matches, and asks the scaler to calculate portions. */
public final class RecipeSearchService implements RecipeSearch {
    private final List<RecipeDataAccessInterface> gateways;
    private final RecipeScaler scaler;

    public RecipeSearchService(List<RecipeDataAccessInterface> gateways, RecipePortionDataAccessInterface portionGateway) {
        this.gateways = List.copyOf(gateways);
        this.scaler = new RecipeScaler(portionGateway);
    }

    @Override
    public MealGeneratorOutputData search(List<FoodItem> foods, double targetCalories, RecipeCuisine cuisine)
            throws IOException, InterruptedException {
        if (cuisine != RecipeCuisine.ANY) {
            MealGeneratorOutputData preferred = searchOnce(foods, targetCalories, cuisine);
            if (preferred != null) {
                return preferred;
            }
        }
        return searchOnce(foods, targetCalories, RecipeCuisine.ANY);
    }

    private MealGeneratorOutputData searchOnce(List<FoodItem> foods, double targetCalories, RecipeCuisine cuisine)
            throws IOException, InterruptedException {
        Map<String, List<FoodItem>> selectedByTerm = new LinkedHashMap<>();
        for (FoodItem food : foods) {
            selectedByTerm.computeIfAbsent(selectedIngredientKey(food.getName()),
                    ignored -> new ArrayList<>()).add(food);
        }
        List<String> terms = List.copyOf(selectedByTerm.keySet());
// Start provider searches in parallel so each can run independently.
        List<CompletableFuture<List<RecipeDataAccessInterface.Match>>> searches = new ArrayList<>();
        for (RecipeDataAccessInterface gateway : gateways) {
            searches.add(searchAsync(gateway, terms, cuisine));
        }

        List<RankedMatch> candidates = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        for (int priority = 0; priority < searches.size(); priority++) {
            RecipeDataAccessInterface gateway = gateways.get(priority);
            try {
                for (RecipeDataAccessInterface.Match match : searches.get(priority).get()) {
                    RankedMatch ranked = new RankedMatch(gateway, match, priority, selectedByTerm);
                    if (match.ingredients.isEmpty() || ranked.used > 0) {
                        candidates.add(ranked);
                    }
                }
            } catch (ExecutionException exception) {
                errors.add(gateway.source() + " search failed ("
                        + exception.getCause().getClass().getSimpleName() + ").");
            }
        }
        if (candidates.isEmpty()) {
            if (cuisine != RecipeCuisine.ANY) {
                return null;
            }
            String details = errors.isEmpty() ? "" : " " + String.join(" ", errors);
            throw new IOException("No recipes found for your selected foods." + details);
        }
// Prefer a full match from the first provider, then rank by overlap, provider order, and missing items.
        candidates.sort(Comparator
                .comparing((RankedMatch recipe) -> !(recipe.priority == 0 && recipe.used == terms.size()))
                .thenComparing(Comparator.comparingInt((RankedMatch recipe) -> recipe.used).reversed())
                .thenComparingInt(recipe -> recipe.priority)
                .thenComparingInt(recipe -> recipe.missingCount));

        MealGeneratorOutputData originalRecipe = null;
        for (RankedMatch candidate : candidates) {
            try {
                List<RecipeDataAccessInterface.Ingredient> details = candidate.gateway.loadIngredients(candidate.match);
                if (details.isEmpty() || countMatches(details, selectedByTerm.keySet()) == 0) {
                    continue;
                }
                List<MeasuredIngredient> ingredients = new ArrayList<>();
                Set<String> missing = new LinkedHashSet<>();
                for (RecipeDataAccessInterface.Ingredient detail : details) {
                    FoodItem selectedFood = selectedFood(detail.name, selectedByTerm);
                    if (selectedFood == null) {
                        missing.add(detail.name);
                    }
                    ingredients.add(new MeasuredIngredient(detail.name, detail.measure, selectedFood,
                            detail.calories));
                }
                MealGeneratorOutputData recipe = scaler.scale(candidate.gateway.source(), candidate.match.title,
                        ingredients, List.copyOf(missing), targetCalories);
                if (recipe.calories != null) {
                    return recipe;
                }
                if (originalRecipe == null) {
                    originalRecipe = recipe;
                }
            } catch (IOException exception) {
                System.err.println("Could not load recipe from " + candidate.gateway.source());
            }
        }
        if (originalRecipe != null || cuisine != RecipeCuisine.ANY) {
            return originalRecipe;
        }
        throw new IOException("Found recipes, but could not load matching ingredients.");
    }

    private static CompletableFuture<List<RecipeDataAccessInterface.Match>> searchAsync(
            RecipeDataAccessInterface gateway, List<String> terms, RecipeCuisine cuisine) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return gateway.findRecipes(terms, cuisine);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new CompletionException(exception);
            } catch (IOException exception) {
                throw new CompletionException(exception);
            }
        }).orTimeout(12, TimeUnit.SECONDS);
    }

    private static int countMatches(List<RecipeDataAccessInterface.Ingredient> ingredients, Set<String> selectedTerms) {
        Set<String> matched = new LinkedHashSet<>();
        for (RecipeDataAccessInterface.Ingredient ingredient : ingredients) {
            String key = matchingIngredientKey(ingredient.name, selectedTerms);
            if (selectedTerms.contains(key)) {
                matched.add(key);
            }
        }
        return matched.size();
    }

    private static FoodItem selectedFood(String name, Map<String, List<FoodItem>> selectedByTerm) {
        String key = ingredientKey(name);
        for (List<FoodItem> options : selectedByTerm.values()) {
            for (FoodItem option : options) {
                if (ingredientKey(option.getName()).equals(key)) {
                    return option;
                }
            }
        }
        List<FoodItem> options = selectedByTerm.getOrDefault(key, List.of());
        return options.size() == 1 ? options.get(0) : null;
    }

    private static final class RankedMatch {
        final RecipeDataAccessInterface gateway;
        final RecipeDataAccessInterface.Match match;
        final int priority;
        final int used;
        final int missingCount;

        RankedMatch(RecipeDataAccessInterface gateway, RecipeDataAccessInterface.Match match, int priority,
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

}
