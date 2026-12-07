package use_case.meal_generator.generate_meal.recipe_search;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parses explicit recipe quantities without assigning weights to ambiguous measures. */
final class RecipeMeasure {
    private static final Pattern QUANTITY = Pattern.compile(
            "^(?:(?:(\\d+)\\s+)?(\\d+)\\s*/\\s*(\\d+)|(\\d+(?:\\.\\d+)?|\\.\\d+))(.*)$");
    private static final Pattern SIZE = Pattern.compile("^(extra large|small|medium|large|jumbo)\\b");
    private static final Pattern UNIT = Pattern.compile(
            "^(fluid ounces?|fl\\.?\\s*oz|kilograms?|kgs?|grams?|gms?|g|ounces?|oz|pounds?|lbs?"
                    + "|millilit(?:er|re)s?|ml|lit(?:er|re)s?|l|tablespoons?|tbsps?|tbs"
                    + "|teaspoons?|tsps?|cups?|pieces?|cloves?|slices?|cans?|pinch(?:es)?|bunch(?:es)?"
                    + "|sprigs?|stalks?|heads?|quarts?|pints?)(?=\\s|[.,(]|$)");
    private static final Set<String> COUNT_PREPARATIONS = Set.of(
            "beaten", "chopped", "diced", "minced", "sliced", "grated", "peeled", "crushed",
            "whole", "ripe", "divided", "finely", "roughly", "lightly", "fresh");
    private static final Map<String, Double> PIECE_GRAMS = Map.of(
            "avocado", 136.0, "cucumber", 301.0);
    private static final Map<String, Double> TABLESPOON_GRAMS = Map.of(
            "olive oil", 13.5, "soy sauce", 16.0, "sake", 14.55,
            "sesame seed", 9.0, "sesame seeds", 9.0);

    final double amount;
    private final String unit;
    private final String size;
    private final String description;

    private RecipeMeasure(double amount, String unit, String size, String description) {
        this.amount = amount;
        this.unit = unit;
        this.size = size;
        this.description = description;
    }

    static RecipeMeasure parse(String text, String name) {
        String normalized = normalize(text).toLowerCase(Locale.ROOT).replaceFirst("^(?:about|approx\\.?|approximately)\\s+", "");
        normalized = normalized.replaceFirst("^a[n]? (?=pinch|clove|sprig|slice|bunch)", "1 ");
        Matcher quantity = QUANTITY.matcher(normalized);
        if (!quantity.matches()) {
            return null;
        }
        String rest = quantity.group(5).strip();
        if (rest.startsWith("/") || rest.matches("^(?:[-–—]|to\\s)\\s*\\d.*")
                || rest.matches("^\\d.*")) {
            return null;
        }
        double amount = quantity.group(4) != null ? Double.parseDouble(quantity.group(4))
                : (quantity.group(1) == null ? 0 : Double.parseDouble(quantity.group(1)))
                + Double.parseDouble(quantity.group(2)) / Double.parseDouble(quantity.group(3));
        if (!RecipeNutrition.positive(amount)) {
            return null;
        }
        Matcher sizeMatch = SIZE.matcher(rest);
        String size = sizeMatch.find() ? sizeMatch.group() : "";
        rest = rest.substring(size.length()).strip();
        Matcher unitMatch = UNIT.matcher(rest);
        if (unitMatch.find()) {
            return new RecipeMeasure(amount, canonicalUnit(unitMatch.group()), size, rest);
        }
        String descriptor = rest.replaceFirst("^[,(]\\s*", "");
        String firstWord = descriptor.split("[\\s,)]", 2)[0];
        String food = name.toLowerCase(Locale.ROOT);
        boolean count = firstWord.isEmpty() || COUNT_PREPARATIONS.contains(firstWord)
                || descriptor.equals(food) || descriptor.startsWith(food + " ")
                || descriptor.startsWith(food + ",") || descriptor.equals(food + "s")
                || descriptor.startsWith(food + "s ") || descriptor.startsWith(food + "s,");
        return new RecipeMeasure(amount, count ? "piece" : null, size, rest);
    }

    Double massGrams() {
        if (unit == null) {
            return null;
        }
        switch (unit) {
            case "gram":
                return amount;
            case "kilogram":
                return validGrams(amount * 1000);
            case "ounce":
                return validGrams(amount * 28.349523125);
            case "pound":
                return validGrams(amount * 453.59237);
            default:
                return null;
        }
    }

    String providerUnit() {
        if (unit == null) {
            return (size + " " + description).strip();
        }
        return unit.equals("piece") && !size.isEmpty() ? size : unit;
    }

    Double referenceGrams(String name) {
        Double grams = null;
        if ("piece".equals(unit) && "egg".equals(name)) {
            // USDA Agriculture Handbook 72, Table 9, edible portion of raw whole eggs.
            if (size.isEmpty() || size.equals("large")) {
                grams = 50.0;
            } else if (size.equals("medium")) {
                grams = 44.0;
            }
        } else if ("piece".equals(unit) && size.isEmpty()) {
            grams = PIECE_GRAMS.get(name);
        } else if ("tablespoon".equals(unit) || "teaspoon".equals(unit)) {
            grams = TABLESPOON_GRAMS.get(name);
            // USDA Agriculture Handbook 72, Table 9, grated Parmesan.
            if ("grated parmesan".equals(name) || ("parmesan".equals(name) && description.contains("grated"))) {
                grams = 5.0;
            }
            if (grams != null && "teaspoon".equals(unit)) {
                grams /= 3;
            }
        }
        return grams == null ? null : validGrams(amount * grams);
    }

    private static Double validGrams(double grams) {
        return RecipeNutrition.positive(grams) ? grams : null;
    }

    private static String canonicalUnit(String unit) {
        if (unit.matches("g|gms?|grams?")) {
            return "gram";
        }
        if (unit.matches("kgs?|kilograms?")) {
            return "kilogram";
        }
        if (unit.matches("oz|ounces?")) {
            return "ounce";
        }
        if (unit.matches("lbs?|pounds?")) {
            return "pound";
        }
        if (unit.matches("tbsps?|tbs|tablespoons?")) {
            return "tablespoon";
        }
        if (unit.matches("tsps?|teaspoons?")) {
            return "teaspoon";
        }
        if (unit.startsWith("fl")) {
            return "fluid ounce";
        }
        if (unit.matches("ml|millilit(?:er|re)s?")) {
            return "milliliter";
        }
        if (unit.matches("l|lit(?:er|re)s?")) {
            return "liter";
        }
        if (unit.equals("pinches")) {
            return "pinch";
        }
        if (unit.equals("bunches")) {
            return "bunch";
        }
        return unit.endsWith("s") ? unit.substring(0, unit.length() - 1) : unit;
    }

    static String normalize(String measure) {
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
                .replaceAll("(?<=\\d)-(?=\\d+\\s*/\\s*\\d+)", " ")
                .strip();
    }

}
