package use_case.meal_generator;

import entity.FoodItem;
import use_case.import_food.FoodDataGateway;
import use_case.meal_generator.RecipePortionGateway.Estimate;
import use_case.meal_generator.RecipeSearchResult.Row;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static use_case.meal_generator.IngredientNames.ingredientKey;
import static use_case.meal_generator.IngredientNames.selectedIngredientKey;

final class RecipeScaler {
    private static final Pattern MASS = Pattern.compile(
            "^(\\d+(?:\\.\\d+)?)\\s*(g|grams?|kg|kilograms?|oz|ounces?|lbs?|pounds?)$",
            Pattern.CASE_INSENSITIVE);
    private final RecipePortionGateway portionGateway;
    private final FoodDataGateway nutritionGateway;

    RecipeScaler(RecipePortionGateway portionGateway, FoodDataGateway nutritionGateway) {
        this.portionGateway = portionGateway;
        this.nutritionGateway = nutritionGateway;
    }

    RecipeSearchResult scale(String source, String title, List<MeasuredIngredient> ingredients,
                             List<String> missing, double target)
            throws InterruptedException {
        List<Row> originalRows = new ArrayList<>();
        List<String> missingLines = new ArrayList<>();

        for (MeasuredIngredient ingredient : ingredients) {
            double weight = gramsForMeasure(ingredient);
            Double grams = Double.isFinite(weight) && weight > 0 ? weight : null;
            Double kcal = null;

            if (isMainIngredient(ingredient.name)) {
                if (grams != null) {
                    if (ingredient.food == null && ingredient.recipeCalories != null) {
                        kcal = ingredient.recipeCalories;
                    } else {
                        Double kcalPer100g = mainCaloriesPer100g(ingredient);
                        if (kcalPer100g != null) {
                            kcal = kcalPer100g * (grams / 100.0);
                        }
                    }
                }
                if (grams == null || kcal == null) {
                    missingLines.add(recipeLine(ingredient));
                }
            }
            originalRows.add(new Row(ingredient.name, grams, kcal, ingredient.measure));
        }

        Map<String, Estimate> estimates = estimateRecipePortions(missingLines);
        double mainTotal = 0;
        boolean allMainAmountsKnown = true;

        for (int i = 0; i < originalRows.size(); i++) {
            MeasuredIngredient ingredient = ingredients.get(i);
            if (!isMainIngredient(ingredient.name)) {
                continue;
            }

            Row row = originalRows.get(i);
            Double grams = row.grams;
            Double kcal = row.calories;
            Estimate estimate = estimates.get(recipeLine(ingredient));

            if (estimate != null && Double.isFinite(estimate.grams) && estimate.grams > 0) {
                if (grams == null) {
                    grams = estimate.grams;
                }
                if (kcal == null) {
                    Double kcalPer100g = mainCaloriesPer100g(ingredient);
                    if (ingredient.food == null && ingredient.recipeCalories != null) {
                        kcal = ingredient.recipeCalories;
                    } else if (kcalPer100g != null) {
                        kcal = kcalPer100g * (grams / 100.0);
                    } else if (estimate.calories != null) {
                        kcal = estimate.calories * (grams / estimate.grams);
                    }
                }
            }

            if (grams == null || kcal == null || !Double.isFinite(kcal) || kcal < 0) {
                allMainAmountsKnown = false;
            } else {
                mainTotal += kcal;
            }
            originalRows.set(i, new Row(row.ingredient, grams, kcal, row.originalMeasure));
        }

        if (!allMainAmountsKnown || !Double.isFinite(mainTotal) || mainTotal <= 0) {
            return result(source, title, missing, originalRows, null);
        }

        double factor = target / mainTotal;
        if (!Double.isFinite(factor) || factor <= 0) {
            return result(source, title, missing, originalRows, null);
        }
        List<Row> scaledRows = new ArrayList<>();
        double scaledMainTotal = 0;
        for (Row row : originalRows) {
            Double grams = row.grams == null ? null : row.grams * factor;
            Double kcal = row.calories == null ? null : row.calories * factor;
            if (grams != null && (!Double.isFinite(grams) || grams <= 0)) {
                return result(source, title, missing, originalRows, null);
            }
            if (kcal != null) {
                scaledMainTotal += kcal;
            }
            String measure = grams == null && !row.originalMeasure.isBlank()
                    ? row.originalMeasure + " (original)" : "";
            scaledRows.add(new Row(row.ingredient, grams, kcal, measure));
        }
        return Double.isFinite(scaledMainTotal) && scaledMainTotal > 0
                ? result(source, title, missing, scaledRows, scaledMainTotal)
                : result(source, title, missing, originalRows, null);
    }

    private Map<String, Estimate> estimateRecipePortions(List<String> lines)
            throws InterruptedException {
        if (portionGateway != null && !lines.isEmpty()) {
            try {
                return portionGateway.estimatePortions(lines);
            } catch (IOException exception) {
                System.err.println("Recipe portion lookup failed.");
            }
        }
        return Map.of();
    }

    private static String recipeLine(MeasuredIngredient ingredient) {
        String measure = normalizeMeasure(ingredient.measure);
        if (measure.toLowerCase(Locale.ROOT).endsWith(" " + ingredient.name.toLowerCase(Locale.ROOT))) {
            return measure;
        }
        return (measure + " " + ingredient.name).strip();
    }

    private static boolean isMainIngredient(String name) {
        String key = ingredientKey(name);
        Set<String> seasonings = Set.of(
                "salt", "pepper", "black pepper", "sugar", "honey",
                "mint", "fresh mint", "lime", "lime juice", "sake"
        );
        return !seasonings.contains(key)
                && !key.endsWith(" oil")
                && !key.endsWith(" sauce")
                && !key.endsWith(" vinegar");
    }

    private Double mainCaloriesPer100g(MeasuredIngredient ingredient)
            throws InterruptedException {
        if (ingredient.food != null) {
            return ingredient.food.getNutritionPer100g().getCalories();
        }
        if (nutritionGateway == null) {
            return null;
        }

        String key = ingredientKey(ingredient.name);
        try {
            for (Map.Entry<Integer, String> match : nutritionGateway.search(key).entrySet()) {
                String description = match.getValue();
                boolean exact = ingredientKey(description).equals(key);
                boolean rawMatch = description.toLowerCase(Locale.ROOT).strip().endsWith(", raw")
                        && selectedIngredientKey(description).equals(key);

                if (exact || rawMatch) {
                    return nutritionGateway.getFood(match.getKey())
                            .getNutritionPer100g().getCalories();
                }
            }
        } catch (IOException exception) {
            System.err.println("Nutrition lookup failed for " + ingredient.name
                    + ": " + exception.getMessage());
        }
        return null;
    }

    private static final Pattern MEASURE = Pattern.compile(
            "^(?:(?:(\\d+)\\s+)?(\\d+)\\s*/\\s*(\\d+)|(\\d+(?:\\.\\d+)?))"
                    + "\\s*([a-z]+(?:\\s+[a-z]+)*)?$",
            Pattern.CASE_INSENSITIVE);

    private double gramsForMeasure(MeasuredIngredient ingredient) throws InterruptedException {
        String measure = normalizeMeasure(ingredient.measure);
        String suffix = " " + ingredient.name.toLowerCase(Locale.ROOT);
        if (measure.toLowerCase(Locale.ROOT).endsWith(suffix)) {
            measure = measure.substring(0, measure.length() - suffix.length()).strip();
        }
        Matcher match = MEASURE.matcher(measure);
        if (!match.matches()) {
            return Double.NaN;
        }

        double amount;
        if (match.group(4) != null) {
            amount = Double.parseDouble(match.group(4));
        } else {
            double denominator = Double.parseDouble(match.group(3));
            if (denominator == 0) {
                return Double.NaN;
            }

            double whole = match.group(1) == null ? 0 : Double.parseDouble(match.group(1));
            amount = whole + Double.parseDouble(match.group(2)) / denominator;
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            return Double.NaN;
        }

        String unit = match.group(5) == null
                ? "piece" : match.group(5).toLowerCase(Locale.ROOT);
        double grams = massGrams(amount + " " + unit);
        if (Double.isFinite(grams)) {
            return grams;
        }

        if (unit.equals("piece")) {
            Double gramsPerPiece = Map.of(
                    "avocado", 136.0,
                    "cucumber", 301.0
            ).get(ingredientKey(ingredient.name));

            if (gramsPerPiece != null) {
                return amount * gramsPerPiece;
            }
        }

        if (unit.equals("tablespoon") || unit.equals("tablespoons") || unit.equals("tbsp")) {
            Double gramsPerSpoon = Map.of(
                    "olive oil", 13.5,
                    "soy sauce", 16.0,
                    "sake", 14.55,
                    "sesame seed", 9.0,
                    "sesame seeds", 9.0
            ).get(ingredientKey(ingredient.name));

            if (gramsPerSpoon != null) {
                return amount * gramsPerSpoon;
            }
        }

        if (portionGateway == null) {
            return Double.NaN;
        }

        try {
            return portionGateway.toGrams(ingredient.name, amount, unit);
        } catch (IOException exception) {
            System.err.println("Weight conversion failed for " + ingredient.name
                    + ": " + exception.getMessage());
            return Double.NaN;
        }
    }

    private static String normalizeMeasure(String measure) {
        return measure
                .replace('\u00A0', ' ')
                .replace('\u202F', ' ')
                .replaceAll("(\\d)(?=[¼½¾⅓⅔⅛⅜⅝⅞])", "$1 ")
                .replace("¼", "1/4")
                .replace("½", "1/2")
                .replace("¾", "3/4")
                .replace("⅓", "1/3")
                .replace("⅔", "2/3")
                .replace("⅛", "1/8")
                .replace("⅜", "3/8")
                .replace("⅝", "5/8")
                .replace("⅞", "7/8")
                .replace('\u2044', '/')
                .strip();
    }

    private static double massGrams(String measure) {
        Matcher match = MASS.matcher(measure);
        if (!match.matches()) {
            return Double.NaN;
        }
        double amount = Double.parseDouble(match.group(1));
        String unit = match.group(2).toLowerCase(Locale.ROOT);
        if (unit.startsWith("k")) {
            return amount * 1000;
        }
        if (unit.equals("oz") || unit.startsWith("ounce")) {
            return amount * 28.349523125;
        }
        if (unit.startsWith("lb") || unit.startsWith("pound")) {
            return amount * 453.59237;
        }
        return amount;
    }

    static final class MeasuredIngredient {
        final String name;
        final String measure;
        final FoodItem food;
        final Double recipeCalories;

        MeasuredIngredient(String name, String measure, FoodItem food, Double recipeCalories) {
            this.name = name;
            this.measure = measure;
            this.food = food;
            this.recipeCalories = recipeCalories;
        }
    }

    private static RecipeSearchResult result(String source, String title, List<String> missing,
                                             List<Row> rows, Double calories) {
        return new RecipeSearchResult(source, title, missing, rows, calories, calories != null);
    }
}
