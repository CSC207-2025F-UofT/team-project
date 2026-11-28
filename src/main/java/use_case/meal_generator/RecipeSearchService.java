package use_case.meal_generator;

import entity.FoodItem;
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
import use_case.import_food.FoodDataGateway;
import use_case.meal_generator.RecipeScaler.MeasuredIngredient;

import static use_case.meal_generator.IngredientNames.ingredientKey;
import static use_case.meal_generator.IngredientNames.matchingIngredientKey;
import static use_case.meal_generator.IngredientNames.selectedIngredientKey;

public final class RecipeSearchService {
    private final List<RecipeGateway> gateways;
    private final RecipeScaler scaler;

    public RecipeSearchService(List<RecipeGateway> gateways, RecipePortionGateway portionGateway,
                               FoodDataGateway nutritionGateway) {
        this.gateways = List.copyOf(gateways);
        this.scaler = new RecipeScaler(portionGateway, nutritionGateway);
    }

    public RecipeSearchResult search(List<FoodItem> foods, double targetCalories)
            throws IOException, InterruptedException {
        return search(foods, targetCalories, RecipeCuisine.ANY);
    }

    public RecipeSearchResult search(List<FoodItem> foods, double targetCalories, RecipeCuisine cuisine)
            throws IOException, InterruptedException {
        if (cuisine != RecipeCuisine.ANY) {
            RecipeSearchResult preferred = searchOnce(foods, targetCalories, cuisine);
            if (preferred != null) {
                return preferred;
            }
        }
        return searchOnce(foods, targetCalories, RecipeCuisine.ANY);
    }

    private RecipeSearchResult searchOnce(List<FoodItem> foods, double targetCalories, RecipeCuisine cuisine)
            throws IOException, InterruptedException {
        Map<String, List<FoodItem>> selectedByTerm = new LinkedHashMap<>();
        for (FoodItem food : foods) {
            selectedByTerm.computeIfAbsent(selectedIngredientKey(food.getName()),
                    ignored -> new ArrayList<>()).add(food);
        }
        List<String> terms = List.copyOf(selectedByTerm.keySet());

        List<CompletableFuture<List<RecipeGateway.Match>>> searches = new ArrayList<>();
        for (RecipeGateway gateway : gateways) {
            searches.add(searchAsync(gateway, terms, cuisine));
        }

        List<RankedMatch> candidates = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        for (int priority = 0; priority < searches.size(); priority++) {
            RecipeGateway gateway = gateways.get(priority);
            try {
                for (RecipeGateway.Match match : searches.get(priority).get()) {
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

        candidates.sort(Comparator
                .comparing((RankedMatch recipe) -> !(recipe.priority == 0 && recipe.used == terms.size()))
                .thenComparing(Comparator.comparingInt((RankedMatch recipe) -> recipe.used).reversed())
                .thenComparingInt(recipe -> recipe.priority)
                .thenComparingInt(recipe -> recipe.missingCount));

        RecipeSearchResult originalRecipe = null;
        for (RankedMatch candidate : candidates) {
            try {
                List<RecipeGateway.Ingredient> details = candidate.gateway.loadIngredients(candidate.match);
                if (details.isEmpty() || countMatches(details, selectedByTerm.keySet()) == 0) {
                    continue;
                }
                List<MeasuredIngredient> ingredients = new ArrayList<>();
                Set<String> missing = new LinkedHashSet<>();
                for (RecipeGateway.Ingredient detail : details) {
                    FoodItem selectedFood = selectedFood(detail.name, selectedByTerm);
                    if (selectedFood == null) {
                        missing.add(detail.name);
                    }
                    ingredients.add(new MeasuredIngredient(detail.name, detail.measure, selectedFood,
                            detail.calories));
                }
                RecipeSearchResult recipe = scaler.scale(candidate.gateway.source(), candidate.match.title,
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

    private static CompletableFuture<List<RecipeGateway.Match>> searchAsync(
            RecipeGateway gateway, List<String> terms, RecipeCuisine cuisine) {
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

    private static int countMatches(List<RecipeGateway.Ingredient> ingredients, Set<String> selectedTerms) {
        Set<String> matched = new LinkedHashSet<>();
        for (RecipeGateway.Ingredient ingredient : ingredients) {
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
        final RecipeGateway gateway;
        final RecipeGateway.Match match;
        final int priority;
        final int used;
        final int missingCount;

        RankedMatch(RecipeGateway gateway, RecipeGateway.Match match, int priority,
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
