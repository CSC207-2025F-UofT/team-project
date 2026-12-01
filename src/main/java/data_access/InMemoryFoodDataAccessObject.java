package data_access;

import entity.FoodItem;
import use_case.add_food.AddFoodDataAccessInterface;
import use_case.meal_generator.MealGeneratorFoodDataAccessInterface;
import use_case.search_food.SearchFoodDataAccessInterface;
import use_case.view_food_bank.ViewFoodBankDataAccessInterface;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * In-memory implementation of food data access operations.
 *
 * <p>Supports Add Food, View Food Bank, Search Food, and Meal Generator
 * use cases through their respective data access interfaces.
 *
 * <p>Food items are stored in a HashMap using their unique IDs.
 * Food names must also be unique, ignoring capitalization
 * and leading or trailing whitespace.
 *
 * <p>The use cases share the same underlying food
 * collection. Search Food retrieves food entries without
 * modifying the repository.
 *
 * <p>Data is not persisted after the application closes.
 */
public class InMemoryFoodDataAccessObject
        implements AddFoodDataAccessInterface,
        ViewFoodBankDataAccessInterface,
        MealGeneratorFoodDataAccessInterface,
        SearchFoodDataAccessInterface {

    /** Stores food items using their unique identifiers. */
    private final Map<String, FoodItem> foods = new HashMap<>();

    /**
     * Checks whether a food with the specified ID exists.
     *
     * @param foodId food identifier to check
     * @return true if the ID already exists, false otherwise
     */
    @Override
    public synchronized boolean existsById(String foodId) {
        return foods.containsKey(foodId);
    }

    /**
     * Checks whether a food with the specified name exists.
     *
     * <p>Name comparisons ignore capitalization and
     * surrounding whitespace.
     *
     * @param name food name to check
     * @return true if an equivalent name exists,
     *         false otherwise
     */
    @Override
    public synchronized boolean existsByName(String name) {
        if (name == null) {
            return false;
        }

        String normalizedName = normalizeName(name);

        for (FoodItem food : foods.values()) {
            if (normalizeName(food.getName())
                    .equals(normalizedName)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Adds a food item to the repository.
     *
     * <p>Rejects foods with duplicate identifiers or names.
     *
     * @param food food item to add
     * @throws IllegalArgumentException if the food is null,
     *                                  its ID already exists,
     *                                  or its name already exists
     */
    @Override
    public synchronized void addFood(FoodItem food) {
        if (food == null) {
            throw new IllegalArgumentException(
                    "Food cannot be null.");
        }

        if (existsById(food.getId())) {
            throw new IllegalArgumentException(
                    "A food with this ID already exists.");
        }

        if (existsByName(food.getName())) {
            throw new IllegalArgumentException(
                    "A food with this name already exists.");
        }

        foods.put(food.getId(), food);
    }

    /**
     * Retrieves a food item using its unique identifier.
     *
     * @param foodId ID of the food to retrieve
     * @return matching food item, or null if none exists
     */
    @Override
    public synchronized FoodItem getFoodById(String foodId) {
        return foods.get(foodId);
    }

    /**
     * Retrieves all foods currently stored in the repository.
     *
     * <p>This operation supports both View Food Bank and
     * Search Food.
     *
     * <p>Returns a new list to prevent callers from directly
     * modifying the repository's internal collection.
     *
     * <p>Search Food performs its filtering and sorting
     * in the interactor rather than inside this DAO.
     *
     * @return list of stored foods, or an empty list
     *         if no foods have been added
     */
    @Override
    public synchronized List<FoodItem> getAllFoods() {
        return new ArrayList<>(foods.values());
    }

    /**
     * Normalizes food names for case-insensitive
     * uniqueness checking.
     *
     * @param name food name to normalize
     * @return trimmed, lowercase name
     */
    private String normalizeName(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }
}
