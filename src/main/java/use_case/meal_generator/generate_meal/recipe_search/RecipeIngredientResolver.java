package use_case.meal_generator.generate_meal.recipe_search;

import entity.FoodItem;
import entity.NutritionTotals;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import use_case.meal_generator.generate_meal.recipe_search.RecipeNutrition.Ingredient;
import use_case.meal_generator.generate_meal.recipe_search.RecipeNutrition.WeightSource;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchDataAccessInterface.IngredientNutrition;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchDataAccessInterface.Macros;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchDataAccessInterface.NutritionLookup;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchDataAccessInterface.PortionDataAccess;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchDataAccessInterface.PortionDataAccess.Estimate;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchHelper.IngredientNames;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchOutputData.Recipe;

/** Resolves the original ingredient weights and nutrition references during recipe search. */
final class RecipeIngredientResolver {
    private static final Logger LOGGER = Logger.getLogger(RecipeIngredientResolver.class.getName());
    private final PortionDataAccess portionGateway;
    private final NutritionLookup nutritionGateway;

    RecipeIngredientResolver(PortionDataAccess portionGateway, NutritionLookup nutritionGateway) {
        this.portionGateway = portionGateway;
        this.nutritionGateway = nutritionGateway;
    }

    Recipe resolve(String source, String title, List<MeasuredIngredient> ingredients,
                   double target, String instructions,
                   Map<String, Optional<IngredientNutrition>> nutritionCache) throws InterruptedException {
        List<Weight> weights = new ArrayList<>();
        Set<String> estimateLines = new LinkedHashSet<>();
        for (MeasuredIngredient ingredient : ingredients) {
            RecipeMeasure measure = RecipeMeasure.parse(ingredient.conversionMeasure, ingredient.name);
            Weight weight = resolveWeight(ingredient, measure);
            weights.add(weight);
            if (measure != null && (weight.grams == null || (ingredient.food == null
                    && (!isKnown(ingredient.recipeCalories) || !ingredient.recipeMacros.isComplete())))) {
                estimateLines.add(recipeLine(ingredient));
            }
        }

        Map<String, Estimate> estimates = estimateRecipePortions(List.copyOf(estimateLines));
        List<Ingredient> resolved = new ArrayList<>();
        for (int index = 0; index < ingredients.size(); index++) {
            MeasuredIngredient ingredient = ingredients.get(index);
            Weight weight = weights.get(index);
            Estimate estimate = estimates.get(recipeLine(ingredient));
            resolved.add(resolveNutrition(ingredient, weight, estimate, nutritionCache));
        }
        return new RecipeNutrition(source, title, instructions, target, resolved).calculate();
    }

    /**
     * Resolves the original portion weight in grams. Prefers an explicit mass
     * in the original measure, then a provider-supplied equivalent mass, a
     * provider unit conversion, and finally a local reference weight.
     */
    private Weight resolveWeight(MeasuredIngredient ingredient, RecipeMeasure measure) throws InterruptedException {
        String name = ingredient.name;
        RecipeMeasure original = ingredient.measure.equals(ingredient.conversionMeasure)
                ? measure : RecipeMeasure.parse(ingredient.measure, name);
        Double originalMass = original == null ? null : original.massGrams();
        if (originalMass != null) {
            return new Weight(originalMass, WeightSource.DIRECT);
        }
        Double providerMass = measure == null ? null : measure.massGrams();
        if (providerMass != null) {
            return new Weight(providerMass, WeightSource.PROVIDER_ESTIMATE);
        }
        RecipeMeasure conversion = measure == null ? original : measure;
        if (conversion == null) {
            return Weight.UNRESOLVED;
        }
        if (portionGateway != null) {
            try {
                double grams = portionGateway.toGrams(name, conversion.amount, conversion.providerUnit());
                if (RecipeNutrition.positive(grams)) {
                    return new Weight(grams, WeightSource.PROVIDER_ESTIMATE);
                }
            } catch (IOException exception) {
                LOGGER.log(Level.FINE, "Weight conversion failed for " + name, exception);
            }
        }
        Double localGrams = conversion.referenceGrams(IngredientNames.ingredientKey(name));
        return localGrams == null ? Weight.UNRESOLVED : new Weight(localGrams, WeightSource.LOCAL_ESTIMATE);
    }

    /**
     * Uses Food Bank nutrition when a matching food is available. Otherwise,
     * converts recipe nutrition to a per-100-gram basis when the weight is known.
     * Fills remaining gaps with a portion estimate, then an external lookup.
     */
    private Ingredient resolveNutrition(MeasuredIngredient ingredient, Weight weight, Estimate estimate,
                                         Map<String, Optional<IngredientNutrition>> cache)
            throws InterruptedException {
        boolean usableEstimate = estimate != null && RecipeNutrition.positive(estimate.grams);
        if (weight.grams == null && usableEstimate) {
            weight = new Weight(estimate.grams, WeightSource.PROVIDER_ESTIMATE);
        }
        Double calories = null;
        Macros macros = Macros.UNKNOWN;
        if (ingredient.food != null) {
            NutritionTotals nutrition = ingredient.food.getNutritionPer100g();
            calories = nutrition.getCalories();
            macros = new Macros(nutrition.getProtein(), nutrition.getCarbs(), nutrition.getFat());
        } else if (weight.grams != null) {
            calories = per100g(ingredient.recipeCalories, weight.grams);
            macros = ingredient.recipeMacros.scale(100 / weight.grams);
        }
        if (usableEstimate) {
            if (!isKnown(calories)) {
                calories = per100g(estimate.calories, estimate.grams);
            }
            macros = macros.withFallback(estimate.macros.scale(100 / estimate.grams));
        }
        if (!isKnown(calories) || !macros.isComplete()) {
            IngredientNutrition food = lookupNutrition(ingredient.name, cache);
            if (food != null) {
                calories = isKnown(calories) ? calories : food.calories;
                macros = macros.withFallback(food.macros);
            }
        }
        return new Ingredient(ingredient.name, ingredient.measure, weight.grams, weight.source,
                isKnown(calories) ? calories : null, macros, false,
                weight.grams == null && isKnown(ingredient.recipeCalories) ? ingredient.recipeCalories : null,
                weight.grams == null ? ingredient.recipeMacros : Macros.UNKNOWN);
    }

    private static Double per100g(Double calories, double grams) {
        return isKnown(calories) ? calories * (100 / grams) : null;
    }

    private static boolean isKnown(Double amount) {
        return amount != null && Double.isFinite(amount) && amount >= 0;
    }

    private static final class Weight {
        static final Weight UNRESOLVED = new Weight(null, WeightSource.UNRESOLVED);
        final Double grams;
        final WeightSource source;

        Weight(Double grams, WeightSource source) {
            this.grams = grams;
            this.source = source;
        }
    }

    private IngredientNutrition lookupNutrition(
            String name, Map<String, Optional<IngredientNutrition>> cache) throws InterruptedException {
        String key = IngredientNames.ingredientKey(name);
        if (nutritionGateway == null || key.isEmpty()) {
            return null;
        }
        if (!cache.containsKey(key)) {
            Optional<IngredientNutrition> result;
            try {
                result = bestNutritionMatch(nutritionGateway.searchNutrition(name), key);
                if (result.isEmpty() && !name.equalsIgnoreCase(key)) {
                    result = bestNutritionMatch(nutritionGateway.searchNutrition(key), key);
                }
            } catch (IOException exception) {
                LOGGER.log(Level.FINE, "Nutrition lookup failed for " + name, exception);
                result = Optional.empty();
            }
            cache.put(key, result);
        }
        return cache.get(key).orElse(null);
    }

    private static Optional<IngredientNutrition> bestNutritionMatch(List<IngredientNutrition> candidates, String key) {
        return candidates.stream().filter(food -> matchScore(food.name, key) > 0)
                .max(Comparator.comparingInt((IngredientNutrition food) -> matchScore(food.name, key))
                        .thenComparingInt(RecipeIngredientResolver::knownNutrients));
    }

    private static int knownNutrients(IngredientNutrition food) {
        int known = food.calories == null ? 0 : 1;
        known += food.macros.protein == null ? 0 : 1;
        known += food.macros.carbs == null ? 0 : 1;
        return known + (food.macros.fat == null ? 0 : 1);
    }

    private static int matchScore(String name, String key) {
        if (IngredientNames.ingredientKey(name).equals(key)) {
            return 2;
        }
        String base = IngredientNames.selectedIngredientKey(name);
        if ((base.equals(key) || base.equals(key + "s"))
                && IngredientNames.ingredientKey(name).endsWith(" raw")) {
            return 1;
        }
        return 0;
    }

    private Map<String, Estimate> estimateRecipePortions(List<String> lines)
            throws InterruptedException {
        if (portionGateway != null && !lines.isEmpty()) {
            try {
                return portionGateway.estimatePortions(lines);
            } catch (IOException exception) {
                LOGGER.log(Level.FINE, "Recipe portion lookup failed", exception);
            }
        }
        return Map.of();
    }

    private static String recipeLine(MeasuredIngredient ingredient) {
        String measure = RecipeMeasure.normalize(ingredient.conversionMeasure);
        if (measure.toLowerCase(Locale.ROOT).endsWith(" " + ingredient.name.toLowerCase(Locale.ROOT))) {
            return measure;
        }
        return (measure + " " + ingredient.name).strip();
    }

    static final class MeasuredIngredient {
        final String name;
        final String measure;
        final String conversionMeasure;
        final FoodItem food;
        final Double recipeCalories;
        final Macros recipeMacros;

        MeasuredIngredient(RecipeSearchDataAccessInterface.Ingredient ingredient, FoodItem food) {
            this.name = ingredient.name;
            this.measure = ingredient.measure;
            this.conversionMeasure = ingredient.conversionMeasure;
            this.food = food;
            this.recipeCalories = ingredient.calories;
            this.recipeMacros = ingredient.macros;
        }
    }
}
