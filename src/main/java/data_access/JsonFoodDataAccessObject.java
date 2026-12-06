package data_access;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;
import entity.FoodItem;
import entity.NutritionTotals;
import use_case.food_bank.FoodBankLookup;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishDataAccessInterface.GeneratedIngredientStore;
import use_case.food_bank.add_food.AddFoodDataAccessInterface;
import use_case.food_bank.delete_food.DeleteFoodDataAccessInterface;
import use_case.food_bank.edit_food.EditFoodDataAccessInterface;
import use_case.food_bank.search_food.SearchFoodDataAccessInterface;
import use_case.food_bank.view_food_bank.ViewFoodBankDataAccessInterface;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.math.BigDecimal;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Local Food Bank repository backed by a versioned JSON file.
 * Use one repository instance per file. Mutations are serialized within that instance.
 * Persistence failures during mutations are reported as UncheckedIOException.
 */
public final class JsonFoodDataAccessObject implements AddFoodDataAccessInterface,
        DeleteFoodDataAccessInterface, EditFoodDataAccessInterface,
        SearchFoodDataAccessInterface, ViewFoodBankDataAccessInterface, FoodBankLookup, GeneratedIngredientStore {

    private static final int SCHEMA_VERSION = 1;
    private static final Gson GSON = new GsonBuilder()
            .setStrictness(Strictness.STRICT)
            .setPrettyPrinting()
            .create();

    private final Path file;
    private Map<String, FoodItem> foods;

    /**
     * Loads an existing Food Bank or starts empty if the file is absent.
     *
     * @param file location of the JSON file
     * @throws IOException if the existing file cannot be read or is invalid
     */
    public JsonFoodDataAccessObject(Path file) throws IOException {
        this.file = Objects.requireNonNull(file, "Food Bank path is required.")
                .toAbsolutePath();
        foods = load();
    }

    @Override
    public synchronized boolean existsById(String foodId) {
        return foods.containsKey(foodId);
    }

    @Override
    public synchronized boolean existsByName(String name) {
        return existsByNameExcludingId(name, null);
    }

    @Override
    public synchronized boolean existsByNameExcludingId(String name, String excludedFoodId) {
        return containsName(foods, name, excludedFoodId);
    }

    @Override
    public synchronized int addMissingFoods(List<FoodItem> ingredients) {
        Map<String, FoodItem> proposed = new LinkedHashMap<>(foods);
        for (FoodItem food : ingredients) {
            FoodItem validated = validatedCopy(food);
            if (!containsName(proposed, validated.getName(), null)) {
                insertNew(proposed, validated);
            }
        }
        int added = proposed.size() - foods.size();
        if (added > 0) {
            commit(proposed);
        }
        return added;
    }

    @Override
    public synchronized void addFood(FoodItem food) {
        if (food == null) {
            throw new IllegalArgumentException("Food cannot be null.");
        }

        FoodItem validated = validatedCopy(food);
        Map<String, FoodItem> proposed = new LinkedHashMap<>(foods);
        insertNew(proposed, validated);
        commit(proposed);
    }

    @Override
    public synchronized void updateFood(FoodItem updatedFood) {
        if (updatedFood == null) {
            throw new IllegalArgumentException("Updated food cannot be null.");
        }

        FoodItem validated = validatedCopy(updatedFood);
        String foodId = validated.getId();
        if (!foods.containsKey(foodId)) {
            throw new IllegalArgumentException("The food to update does not exist.");
        }
        if (containsName(foods, validated.getName(), foodId)) {
            throw new IllegalArgumentException("Another food already uses this name.");
        }

        Map<String, FoodItem> proposed = new LinkedHashMap<>(foods);
        proposed.put(foodId, validated);
        commit(proposed);
    }

    @Override
    public synchronized void deleteFood(String foodId) {
        if (foodId == null || foodId.isBlank()) {
            throw new IllegalArgumentException("Food ID cannot be empty.");
        }
        if (!foods.containsKey(foodId)) {
            throw new IllegalArgumentException("The food to delete does not exist.");
        }

        Map<String, FoodItem> proposed = new LinkedHashMap<>(foods);
        proposed.remove(foodId);
        commit(proposed);
    }

    @Override
    public synchronized FoodItem getFoodById(String foodId) {
        return foods.get(foodId);
    }

    @Override
    public synchronized List<FoodItem> getAllFoods() {
        return new ArrayList<>(foods.values());
    }

    private Map<String, FoodItem> load() throws IOException {
        Reader reader;
        try {
            reader = Files.newBufferedReader(file);
        } catch (NoSuchFileException exception) {
            // A dangling link is an existing entry, not an empty Food Bank.
            if (Files.isSymbolicLink(file)) {
                throw exception;
            }
            return new LinkedHashMap<>();
        }

        try (Reader input = reader) {
            JsonElement document = GSON.fromJson(input, JsonElement.class);
            if (document == null || !document.isJsonObject()) {
                throw new IllegalArgumentException("Expected a Food Bank JSON object.");
            }

            JsonObject root = document.getAsJsonObject();
            JsonElement version = root.get("schemaVersion");
            if (!isNumber(version)
                    || version.getAsBigDecimal().compareTo(BigDecimal.valueOf(SCHEMA_VERSION)) != 0) {
                throw new IllegalArgumentException("Unsupported Food Bank schema version.");
            }

            JsonElement records = root.get("foods");
            if (records == null || !records.isJsonArray()) {
                throw new IllegalArgumentException("Expected a foods array.");
            }

            Map<String, FoodItem> loaded = new LinkedHashMap<>();
            for (JsonElement record : records.getAsJsonArray()) {
                if (!record.isJsonObject()) {
                    throw new IllegalArgumentException("Expected a food record object.");
                }
                JsonObject fields = record.getAsJsonObject();
                FoodItem food = new FoodItem(
                        textField(fields, "id"), textField(fields, "name"),
                        new NutritionTotals(nutrient(fields, "calories"),
                                nutrient(fields, "protein"), nutrient(fields, "carbs"),
                                nutrient(fields, "fat")));
                insertNew(loaded, food);
            }
            return loaded;
        } catch (JsonParseException | IllegalArgumentException exception) {
            throw new IOException("Invalid Food Bank JSON in " + file, exception);
        }
    }

    private void commit(Map<String, FoodItem> proposed) {
        try {
            write(proposed);
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not save Food Bank to " + file, exception);
        }
        foods = proposed;
    }

    private void write(Map<String, FoodItem> proposed) throws IOException {
        JsonArray records = new JsonArray();
        for (FoodItem food : proposed.values()) {
            NutritionTotals nutrition = food.getNutritionPer100g();
            JsonObject record = new JsonObject();
            record.addProperty("id", food.getId());
            record.addProperty("name", food.getName());
            record.addProperty("calories", nutrition.getCalories());
            record.addProperty("protein", nutrition.getProtein());
            record.addProperty("carbs", nutrition.getCarbs());
            record.addProperty("fat", nutrition.getFat());
            records.add(record);
        }
        JsonObject document = new JsonObject();
        document.addProperty("schemaVersion", SCHEMA_VERSION);
        document.add("foods", records);

        Path directory = Files.createDirectories(file.getParent());
        Path temporary = Files.createTempFile(directory, "food-bank-", ".tmp");
        try {
            try (Writer output = Files.newBufferedWriter(temporary)) {
                GSON.getAdapter(JsonElement.class).write(GSON.newJsonWriter(output), document);
            }
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                throw new IOException("Food Bank requires atomic file replacement.", exception);
            }
        } catch (IOException | RuntimeException exception) {
            try {
                Files.deleteIfExists(temporary);
            } catch (IOException | SecurityException cleanupFailure) {
                exception.addSuppressed(cleanupFailure);
            }
            throw exception;
        }
    }

    private static void insertNew(Map<String, FoodItem> target, FoodItem food) {
        if (target.containsKey(food.getId())) {
            throw new IllegalArgumentException("A food with this ID already exists.");
        }
        if (containsName(target, food.getName(), null)) {
            throw new IllegalArgumentException("A food with this name already exists.");
        }
        target.put(food.getId(), food);
    }

    private static boolean containsName(
            Map<String, FoodItem> target, String name, String excludedFoodId) {
        if (name == null) {
            return false;
        }
        String normalized = normalizeName(name);
        for (FoodItem food : target.values()) {
            if (!food.getId().equals(excludedFoodId)
                    && normalizeName(food.getName()).equals(normalized)) {
                return true;
            }
        }
        return false;
    }

    private static String normalizeName(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }

    private static FoodItem validatedCopy(FoodItem food) {
        NutritionTotals nutrition = food.getNutritionPer100g();
        if (nutrition == null) {
            throw new IllegalArgumentException("Nutrition information cannot be null.");
        }
        return new FoodItem(food.getId(), food.getName(),
                new NutritionTotals(nutrition.getCalories(), nutrition.getProtein(),
                        nutrition.getCarbs(), nutrition.getFat()));
    }

    private static String textField(JsonObject fields, String name) {
        JsonElement value = fields.get(name);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException("Expected a string for " + name + ".");
        }
        return value.getAsString();
    }

    private static double nutrient(JsonObject fields, String name) {
        JsonElement value = fields.get(name);
        if (!isNumber(value) || value.getAsBigDecimal().signum() < 0) {
            throw new IllegalArgumentException("Expected a non-negative number for " + name + ".");
        }
        return value.getAsDouble();
    }

    private static boolean isNumber(JsonElement value) {
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber();
    }
}
