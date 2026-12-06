package demo;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Generates synthetic nutrition data for the NutriTrack presentation.
 * This utility is executed manually and never during application startup.
 */
public final class GenerateDemoData {

    private static final LocalDate START_DATE =
            LocalDate.of(2026, 11, 22);

    private static final int DAY_COUNT = 15;
    private static final int RANDOM_SEED = 207;

    private static final Gson GSON =
            new GsonBuilder().setPrettyPrinting().create();

    private static final double[] DAILY_FACTORS = {
        0.88, 1.18, 0.95, 1.22, 0.82, 1.12, 1.05,
        0.97, 1.03, 0.94, 1.06, 0.98, 1.08, 0.96, 1.00
    };

    private static final List<Food> FOODS = List.of(
        new Food("Chicken Breast", 165, 31, 0, 3.6),
        new Food("Chicken Thigh", 209, 26, 0, 10.9),
        new Food("Lean Ground Beef", 217, 26, 0, 12),
        new Food("Beef Steak", 250, 26, 0, 15),
        new Food("Pork Tenderloin", 143, 26, 0, 3.5),
        new Food("Turkey Breast", 135, 29, 0, 1.6),
        new Food("Salmon", 208, 20, 0, 13),
        new Food("Tuna", 132, 29, 0, 1),
        new Food("Shrimp", 99, 24, 0.2, 0.3),
        new Food("Cod", 105, 23, 0, 0.9),
        new Food("White Rice", 130, 2.7, 28, 0.3),
        new Food("Brown Rice", 123, 2.7, 25.6, 1),
        new Food("Cooked Pasta", 158, 5.8, 31, 0.9),
        new Food("Oats", 389, 16.9, 66.3, 6.9),
        new Food("Whole Wheat Bread", 247, 13, 41, 3.4),
        new Food("Bagel", 250, 10, 49, 1.5),
        new Food("Sweet Potato", 90, 2, 20.7, 0.2),
        new Food("Potato", 87, 1.9, 20.1, 0.1),
        new Food("Cooked Quinoa", 120, 4.4, 21.3, 1.9),
        new Food("Flour Tortilla", 312, 8, 52, 8),
        new Food("Broccoli", 35, 2.4, 7.2, 0.4),
        new Food("Spinach", 23, 2.9, 3.6, 0.4),
        new Food("Carrot", 41, 0.9, 9.6, 0.2),
        new Food("Cucumber", 15, 0.7, 3.6, 0.1),
        new Food("Tomato", 18, 0.9, 3.9, 0.2),
        new Food("Bell Pepper", 31, 1, 6, 0.3),
        new Food("Mushroom", 22, 3.1, 3.3, 0.3),
        new Food("Green Beans", 35, 1.9, 7.9, 0.3),
        new Food("Lettuce", 15, 1.4, 2.9, 0.2),
        new Food("Cauliflower", 25, 1.9, 5, 0.3),
        new Food("Apple", 52, 0.3, 13.8, 0.2),
        new Food("Banana", 89, 1.1, 22.8, 0.3),
        new Food("Blueberries", 57, 0.7, 14.5, 0.3),
        new Food("Strawberries", 32, 0.7, 7.7, 0.3),
        new Food("Orange", 47, 0.9, 11.8, 0.1),
        new Food("Avocado", 160, 2, 8.5, 14.7),
        new Food("Whole Egg", 143, 12.6, 0.7, 9.5),
        new Food("Egg White", 52, 10.9, 0.7, 0.2),
        new Food("Greek Yogurt", 59, 10, 3.6, 0.4),
        new Food("2% Milk", 50, 3.4, 4.8, 2),
        new Food("Cheddar Cheese", 403, 25, 1.3, 33),
        new Food("Cottage Cheese", 98, 11, 3.4, 4.3),
        new Food("Firm Tofu", 144, 17.3, 2.8, 8.7),
        new Food("Cooked Chickpeas", 164, 8.9, 27.4, 2.6),
        new Food("Almonds", 579, 21.2, 21.6, 49.9),
        new Food("Peanut Butter", 588, 25, 20, 50),
        new Food("Olive Oil", 884, 0, 0, 100),
        new Food("Dark Chocolate", 598, 7.8, 45.9, 42.6),
        new Food("Whey Protein Powder", 400, 80, 10, 5),
        new Food("Granola", 471, 10, 64, 20)
    );

    private static final List<List<PortionSpec>> BREAKFASTS = List.of(
        List.of(new PortionSpec("Oats", 80), new PortionSpec("2% Milk", 250), new PortionSpec("Banana", 120), new PortionSpec("Whey Protein Powder", 30)),
        List.of(new PortionSpec("Whole Egg", 150), new PortionSpec("Whole Wheat Bread", 100), new PortionSpec("Avocado", 60), new PortionSpec("Orange", 150)),
        List.of(new PortionSpec("Greek Yogurt", 250), new PortionSpec("Granola", 80), new PortionSpec("Blueberries", 100), new PortionSpec("Almonds", 25)),
        List.of(new PortionSpec("Bagel", 100), new PortionSpec("Whole Egg", 100), new PortionSpec("Cheddar Cheese", 30), new PortionSpec("2% Milk", 250))
    );

    private static final List<List<PortionSpec>> LUNCHES = List.of(
        List.of(new PortionSpec("Chicken Breast", 180), new PortionSpec("White Rice", 250), new PortionSpec("Broccoli", 150), new PortionSpec("Olive Oil", 10)),
        List.of(new PortionSpec("Lean Ground Beef", 160), new PortionSpec("Cooked Pasta", 250), new PortionSpec("Tomato", 120), new PortionSpec("Olive Oil", 8)),
        List.of(new PortionSpec("Salmon", 180), new PortionSpec("Brown Rice", 200), new PortionSpec("Spinach", 100), new PortionSpec("Carrot", 100)),
        List.of(new PortionSpec("Turkey Breast", 180), new PortionSpec("Flour Tortilla", 100), new PortionSpec("Avocado", 60), new PortionSpec("Lettuce", 80), new PortionSpec("Tomato", 80)),
        List.of(new PortionSpec("Firm Tofu", 200), new PortionSpec("White Rice", 250), new PortionSpec("Bell Pepper", 120), new PortionSpec("Olive Oil", 10)),
        List.of(new PortionSpec("Shrimp", 200), new PortionSpec("Cooked Quinoa", 250), new PortionSpec("Cucumber", 100), new PortionSpec("Olive Oil", 12))
    );

    private static final List<List<PortionSpec>> DINNERS = List.of(
        List.of(new PortionSpec("Beef Steak", 180), new PortionSpec("Potato", 300), new PortionSpec("Green Beans", 150), new PortionSpec("Olive Oil", 10)),
        List.of(new PortionSpec("Chicken Thigh", 200), new PortionSpec("Brown Rice", 220), new PortionSpec("Cauliflower", 150)),
        List.of(new PortionSpec("Salmon", 180), new PortionSpec("Sweet Potato", 250), new PortionSpec("Broccoli", 150), new PortionSpec("Olive Oil", 8)),
        List.of(new PortionSpec("Pork Tenderloin", 200), new PortionSpec("Cooked Quinoa", 250), new PortionSpec("Mushroom", 150), new PortionSpec("Olive Oil", 10)),
        List.of(new PortionSpec("Cod", 220), new PortionSpec("Cooked Pasta", 250), new PortionSpec("Spinach", 100), new PortionSpec("Olive Oil", 15)),
        List.of(new PortionSpec("Tuna", 180), new PortionSpec("Cooked Chickpeas", 200), new PortionSpec("Avocado", 80), new PortionSpec("Tomato", 100))
    );

    private static final List<List<PortionSpec>> SNACKS = List.of(
        List.of(new PortionSpec("Greek Yogurt", 200), new PortionSpec("Apple", 180), new PortionSpec("Almonds", 25)),
        List.of(new PortionSpec("Whey Protein Powder", 30), new PortionSpec("Banana", 120), new PortionSpec("Peanut Butter", 25)),
        List.of(new PortionSpec("Cottage Cheese", 200), new PortionSpec("Strawberries", 150), new PortionSpec("Dark Chocolate", 25)),
        List.of(new PortionSpec("2% Milk", 250), new PortionSpec("Whole Wheat Bread", 60), new PortionSpec("Peanut Butter", 30))
    );

    private GenerateDemoData() {
    }

    /**
     * Generates sample databases without overwriting existing files.
     *
     * @param args one argument specifying the output directory
     * @throws IOException if the output cannot be written
     */
    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            throw new IllegalArgumentException(
                    "Usage: GenerateDemoData <output-directory>");
        }

        Path directory = Path.of(args[0]);
        Path foodPath = directory.resolve("food_bank_sample.json");
        Path historyPath = directory.resolve("user_history_sample.json");

        if (Files.exists(foodPath) || Files.exists(historyPath)) {
            throw new IOException(
                    "Output files already exist. Choose a new directory.");
        }

        Files.createDirectories(directory);

        writeJson(foodPath, generateFoodBank());
        writeJson(historyPath, generateHistory());

        System.out.println("Generated " + FOODS.size() + " foods.");
        System.out.println("Generated " + DAY_COUNT + " days of history.");
        System.out.println("Output: " + directory.toAbsolutePath());
    }

    private static Map<String, Object> generateFoodBank() {
        List<Map<String, Object>> foods = new ArrayList<>();

        for (Food food : FOODS) {
            Map<String, Object> entry = object(
                    "id", stableId("food/" + food.name),
                    "name", food.name);

            entry.putAll(food.nutrition(100));
            foods.add(entry);
        }

        return object("schemaVersion", 1, "foods", foods);
    }

    private static Map<String, Object> generateHistory() {
        Random random = new Random(RANDOM_SEED);
        Map<String, Food> foodLookup = new LinkedHashMap<>();

        for (Food food : FOODS) {
            foodLookup.put(food.name, food);
        }

        List<Map<String, Object>> days = new ArrayList<>();

        for (int index = 0; index < DAY_COUNT; index++) {
            LocalDate date = START_DATE.plusDays(index);
            days.add(generateDay(date, index, foodLookup, random));
        }

        return object("schemaVersion", 1, "days", days);
    }

    private static Map<String, Object> generateDay(
            LocalDate date,
            int index,
            Map<String, Food> foodLookup,
            Random random) {

        Map<String, List<PortionSpec>> templates =
                new LinkedHashMap<>();

        templates.put("Breakfast",
                BREAKFASTS.get(index % BREAKFASTS.size()));

        templates.put("Lunch",
                LUNCHES.get(index % LUNCHES.size()));

        templates.put("Dinner",
                DINNERS.get((index + 2) % DINNERS.size()));

        if (index % 4 != 0) {
            templates.put("Snack",
                    SNACKS.get(index % SNACKS.size()));
        }

        List<Map<String, Object>> plannedSlots = new ArrayList<>();
        List<Map<String, Object>> actualSlots = new ArrayList<>();
        List<Map<String, Object>> plannedMeals = new ArrayList<>();
        List<Map<String, Object>> recordedMeals = new ArrayList<>();

        for (Map.Entry<String, List<PortionSpec>> entry
                : templates.entrySet()) {

            String name = entry.getKey();

            String plannedSlotId =
                    stableId(date + "/planned/slot/" + name);

            String actualSlotId =
                    stableId(date + "/actual/slot/" + name);

            plannedSlots.add(object(
                    "id", plannedSlotId,
                    "name", name));

            actualSlots.add(object(
                    "id", actualSlotId,
                    "name", name));

            List<Map<String, Object>> plannedPortions =
                    new ArrayList<>();

            List<PortionSpec> adjustedPortions =
                    new ArrayList<>();

            for (PortionSpec spec : entry.getValue()) {
                int grams = Math.max(1, (int) Math.round(
                        spec.grams * uniform(random, 0.92, 1.08)));

                plannedPortions.add(
                        makePortion(foodLookup.get(spec.name), grams));

                adjustedPortions.add(
                        new PortionSpec(spec.name, grams));
            }

            plannedMeals.add(object(
                    "id", stableId(date + "/planned/meal/" + name),
                    "mealSlotId", plannedSlotId,
                    "portions", plannedPortions));

            boolean lastDay = index == DAY_COUNT - 1;

            if (lastDay && !name.equals("Breakfast")
                    && !name.equals("Lunch")) {
                continue;
            }

            for (int portionIndex = 0;
                    portionIndex < adjustedPortions.size();
                    portionIndex++) {

                PortionSpec spec = adjustedPortions.get(portionIndex);

                double factor = DAILY_FACTORS[index]
                        * uniform(random, 0.90, 1.10);

                int actualGrams = Math.max(
                        1, (int) Math.round(spec.grams * factor));

                recordedMeals.add(object(
                        "id", stableId(date + "/actual/meal/"
                                + name + "/" + portionIndex),
                        "mealSlotId", actualSlotId,
                        "consumedAt", date + "T" + mealTime(name),
                        "portions", List.of(makePortion(
                                foodLookup.get(spec.name),
                                actualGrams))));
            }
        }

        return object(
                "date", date.toString(),
                "schedule", object("slots", plannedSlots),
                "plan", object(
                        "id", stableId(date + "/plan"),
                        "plannedMeals", plannedMeals),
                "foodLog", object(
                        "id", stableId(date + "/log"),
                        "actualSlots", actualSlots,
                        "recordedMeals", recordedMeals));
    }

    private static Map<String, Object> makePortion(
            Food food, int grams) {

        return object(
                "foodId", stableId("food/" + food.name),
                "foodName", food.name,
                "quantityGrams", grams,
                "nutrition", food.nutrition(grams));
    }

    private static String mealTime(String name) {
        switch (name) {
            case "Breakfast":
                return "08:00:00";
            case "Lunch":
                return "12:30:00";
            case "Dinner":
                return "18:30:00";
            case "Snack":
                return "15:30:00";
            default:
                throw new IllegalArgumentException(
                        "Unknown meal: " + name);
        }
    }

    private static double uniform(
            Random random, double lower, double upper) {

        return lower + random.nextDouble() * (upper - lower);
    }

    private static String stableId(String label) {
        return UUID.nameUUIDFromBytes(
                ("nutritrack-demo/" + label)
                        .getBytes(StandardCharsets.UTF_8))
                .toString();
    }

    private static double round(double value) {
        return Math.round(value * 1_000_000.0) / 1_000_000.0;
    }

    private static Map<String, Object> object(Object... entries) {
        Map<String, Object> result = new LinkedHashMap<>();

        for (int index = 0; index < entries.length; index += 2) {
            result.put((String) entries[index], entries[index + 1]);
        }

        return result;
    }

    private static void writeJson(
            Path path, Map<String, Object> data) throws IOException {

        Files.writeString(
                path,
                GSON.toJson(data) + System.lineSeparator(),
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE);
    }

    private static final class Food {
        private final String name;
        private final double calories;
        private final double protein;
        private final double carbs;
        private final double fat;

        private Food(String name, double calories,
                     double protein, double carbs, double fat) {

            this.name = name;
            this.calories = calories;
            this.protein = protein;
            this.carbs = carbs;
            this.fat = fat;
        }

        private Map<String, Object> nutrition(int grams) {
            return object(
                    "calories", round(calories * grams / 100),
                    "protein", round(protein * grams / 100),
                    "carbs", round(carbs * grams / 100),
                    "fat", round(fat * grams / 100));
        }
    }

    private static final class PortionSpec {
        private final String name;
        private final int grams;

        private PortionSpec(String name, int grams) {
            this.name = name;
            this.grams = grams;
        }
    }
}
