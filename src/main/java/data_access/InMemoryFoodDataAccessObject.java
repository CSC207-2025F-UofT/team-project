
package data_access;

import entity.FoodItem;
import use_case.add_food.AddFoodDataAccessInterface;
import use_case.edit_food.EditFoodDataAccessInterface;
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
 * <p>Supports the Add Food, View Food Bank, Search Food,
 * and Edit Food use cases through their respective
 * data access interfaces.</p>
 *
 * <p>Food items are stored in a HashMap using their unique
 * identifiers. Food names must also be unique, ignoring
 * capitalization and surrounding whitespace.</p>
 *
 * <p>All food-management use cases share the same underlying
 * food collection. Search Food retrieves food entries without
 * modifying the repository, while Edit Food replaces an
 * existing entry without changing its identifier.</p>
 *
 * <p>Data is not persisted after the application closes.</p>
 */
public class InMemoryFoodDataAccessObject
        implements AddFoodDataAccessInterface,
        ViewFoodBankDataAccessInterface,
        SearchFoodDataAccessInterface,
        EditFoodDataAccessInterface {

    /** Stores food items using their unique identifiers. */
    private final Map<String, FoodItem> foods = new HashMap<>();

    /**
     * Checks whether a food with the specified ID exists.
     *
     * @param foodId food identifier to check
     * @return true if the ID already exists, false otherwise
     */
    @Override
    public boolean existsById(String foodId) {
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
    public boolean existsByName(String name) {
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
     * This allows users to edit a food without changing its
     * name or to modify only the name's capitalization.</p>
     *
     * <p>Names are compared without regard to capitalization
     * or surrounding whitespace.</p>
     *
     * @param name proposed food name
     * @param excludedFoodId identifier of the food being edited
     * @return true if another food has an equivalent name,
     *         false otherwise
     */
    @Override
    public boolean existsByNameExcludingId(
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
    public void addFood(FoodItem food) {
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
    public FoodItem getFoodById(String foodId) {
        return foods.get(foodId);
    }

    /**
     * Replaces an existing food item in the repository.
     *
     * <p>The updated food must have an identifier already
     * present in the repository. The existing identifier is
     * preserved, so editing does not create another entry.</p>
     *
     * <p>The proposed name must not conflict with another
     * food's name, ignoring capitalization and surrounding
     * whitespace.</p>
     *
     * <p>All validation is completed before replacing the
     * existing map entry. A rejected update therefore leaves
     * the stored food unchanged.</p>
     *
     * @param updatedFood replacement food information
     * @throws IllegalArgumentException if the food is null,
     *                                  does not exist, or
     *                                  has a conflicting name
     */
    @Override
    public void updateFood(FoodItem updatedFood) {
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
    public List<FoodItem> getAllFoods() {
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