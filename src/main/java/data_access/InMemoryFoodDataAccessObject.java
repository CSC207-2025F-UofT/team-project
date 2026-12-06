package data_access;

import entity.FoodItem;
import use_case.food_bank.FoodBankLookup;
import use_case.meal_generator.save_generated_dish.SaveGeneratedDishDataAccessInterface.GeneratedIngredientStore;
import use_case.food_bank.add_food.AddFoodDataAccessInterface;
import use_case.food_bank.delete_food.DeleteFoodDataAccessInterface;
import use_case.food_bank.edit_food.EditFoodDataAccessInterface;
import use_case.food_bank.search_food.SearchFoodDataAccessInterface;
import use_case.food_bank.view_food_bank.ViewFoodBankDataAccessInterface;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * In-memory implementation of food data access operations.
 *
 * <p>Supports Add Food, View Food Bank, Search Food, Edit Food, Delete Food,
 * and read-only Food Bank lookups.</p>
 *
 * <p>Food items are stored in a HashMap using their unique IDs.
 * Food names must also be unique, ignoring capitalization
 * and leading or trailing whitespace.</p>
 *
 * <p>The use cases share the same underlying food
 * collection. Search Food retrieves food entries without
 * modifying the repository, Edit Food updates existing
 * entries without changing their unique identifiers,
 * and Delete Food removes existing entries by ID.</p>
 *
 * <p>Data is not persisted after the application closes.</p>
 */
public class InMemoryFoodDataAccessObject
        implements AddFoodDataAccessInterface,
        ViewFoodBankDataAccessInterface,
        SearchFoodDataAccessInterface,
        EditFoodDataAccessInterface,
        DeleteFoodDataAccessInterface,
        FoodBankLookup, GeneratedIngredientStore {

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
     * surrounding whitespace.</p>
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
     * Checks whether another food uses the specified name.
     *
     * <p>The food identified by excludedFoodId is ignored.
     * This allows an existing food to retain its name or
     * change only its capitalization.</p>
     *
     * <p>Name comparisons ignore capitalization and
     * surrounding whitespace.</p>
     *
     * @param name proposed food name
     * @param excludedFoodId identifier of the food being edited
     * @return true if another food has an equivalent name,
     *         false otherwise
     */
    @Override
    public synchronized boolean existsByNameExcludingId(
            String name,
            String excludedFoodId) {

        if (name == null) {
            return false;
        }

        String normalizedName = normalizeName(name);

        for (FoodItem food : foods.values()) {
            if (!food.getId().equals(excludedFoodId)
                    && normalizeName(food.getName())
                    .equals(normalizedName)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public synchronized int addMissingFoods(List<FoodItem> ingredients) {
        Map<String, FoodItem> proposed = new HashMap<>(foods);
        for (FoodItem food : ingredients) {
            String name = normalizeName(food.getName());
            boolean alreadyExists = proposed.values().stream()
                    .anyMatch(existing -> normalizeName(existing.getName()).equals(name));
            if (!alreadyExists && proposed.putIfAbsent(food.getId(), food) != null) {
                throw new IllegalArgumentException("A food with this ID already exists.");
            }
        }
        int added = proposed.size() - foods.size();
        foods.putAll(proposed);
        return added;
    }

    /**
     * Adds a food item to the repository.
     *
     * <p>Rejects foods with duplicate identifiers or names.</p>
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
     * Updates an existing food item in the repository.
     *
     * <p>The updated food must already exist in the repository.
     * Its unique identifier is preserved, and the existing
     * entry is replaced rather than creating a new food.</p>
     *
     * <p>Duplicate names are rejected using case-insensitive
     * comparison, excluding the food being updated.</p>
     *
     * <p>All validation is performed before replacing the
     * existing entry, ensuring that a rejected update
     * does not modify the stored food.</p>
     *
     * @param updatedFood food containing the updated information
     * @throws IllegalArgumentException if updatedFood is null,
     *                                  its ID does not exist,
     *                                  or its name conflicts
     *                                  with another food
     */
    @Override
    public synchronized void updateFood(FoodItem updatedFood) {
        if (updatedFood == null) {
            throw new IllegalArgumentException(
                    "Updated food cannot be null.");
        }

        String foodId = updatedFood.getId();

        if (!existsById(foodId)) {
            throw new IllegalArgumentException(
                    "The food to update does not exist.");
        }

        if (existsByNameExcludingId(
                updatedFood.getName(), foodId)) {
            throw new IllegalArgumentException(
                    "Another food already uses this name.");
        }

        foods.put(foodId, updatedFood);
    }

    /**
     * Deletes an existing food from the repository.
     *
     * <p>The food is identified by its unique ID.
     * Only the matching food entry is removed.</p>
     *
     * <p>Previously created planned and recorded food
     * portions are not modified because they retain
     * their own nutritional snapshots.</p>
     *
     * @param foodId unique identifier of the food to delete
     * @throws IllegalArgumentException if the identifier
     *                                  is null or blank,
     *                                  or the food does not exist
     */
    @Override
    public synchronized void deleteFood(String foodId) {
        if (foodId == null || foodId.isBlank()) {
            throw new IllegalArgumentException(
                    "Food ID cannot be empty.");
        }

        if (!existsById(foodId)) {
            throw new IllegalArgumentException(
                    "The food to delete does not exist.");
        }

        foods.remove(foodId);
    }

    /**
     * Retrieves all foods currently stored in the repository.
     *
     * <p>This operation supports both View Food Bank and
     * Search Food.</p>
     *
     * <p>Returns a new list to prevent callers from directly
     * modifying the repository's internal collection.</p>
     *
     * <p>Search Food performs its filtering and sorting
     * in the interactor rather than inside this DAO.</p>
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
