package use_case.food_bank.search_food;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Output data for the Search Food use case.
 *
 * <p>Contains the food entries matching the user's search
 * query and an informational message describing the result.
 *
 * <p>Each food is represented by an immutable data transfer
 * object containing only the information required by the
 * presentation layer.
 *
 * <p>This class does not perform searching or access
 * the food repository.
 */
public class SearchFoodOutputData {

    /** Foods matching the search query. */
    private final List<FoodData> foods;

    /** Message describing the search result. */
    private final String message;

    /**
     * Constructs the output data for a successful search.
     *
     * <p>The supplied list is copied to prevent external
     * modifications to the search results.
     *
     * @param foods matching food entries
     * @param message message describing the search result
     * @throws IllegalArgumentException if an argument is null
     */
    public SearchFoodOutputData(
            List<FoodData> foods,
            String message) {

        if (foods == null || message == null) {
            throw new IllegalArgumentException(
                    "Search output data cannot be null.");
        }

        this.foods = Collections.unmodifiableList(
                new ArrayList<>(foods));
        this.message = message;
    }

    /**
     * Returns the matching food entries.
     *
     * @return unmodifiable list of matching foods
     */
    public List<FoodData> getFoods() {
        return foods;
    }

    /**
     * Returns the result message.
     *
     * @return message describing the search result
     */
    public String getMessage() {
        return message;
    }

    /**
     * Immutable representation of a food search result.
     *
     * <p>Stores the food's unique identifier, name, and
     * nutritional information per 100 grams.
     *
     * <p>This DTO allows the presentation layer to display
     * results without depending directly on FoodItem entities.
     */
    public static final class FoodData {

        /** Unique identifier of the food. */
        private final String id;

        /** Name of the food. */
        private final String name;

        /** Calories per 100 grams, measured in kcal. */
        private final double calories;

        /** Protein per 100 grams, measured in grams. */
        private final double protein;

        /** Carbohydrates per 100 grams, measured in grams. */
        private final double carbs;

        /** Fat per 100 grams, measured in grams. */
        private final double fat;

        /**
         * Constructs a food search result.
         *
         * @param id unique food identifier
         * @param name food name
         * @param calories calories per 100 grams
         * @param protein protein per 100 grams
         * @param carbs carbohydrates per 100 grams
         * @param fat fat per 100 grams
         * @throws IllegalArgumentException if an argument is invalid
         */
        public FoodData(
                String id,
                String name,
                double calories,
                double protein,
                double carbs,
                double fat) {

            if (id == null || id.trim().isEmpty()
                    || name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Food ID and name cannot be empty.");
            }

            if (!isValidNutrition(calories)
                    || !isValidNutrition(protein)
                    || !isValidNutrition(carbs)
                    || !isValidNutrition(fat)) {
                throw new IllegalArgumentException(
                        "Nutritional values must be finite and nonnegative.");
            }

            this.id = id;
            this.name = name;
            this.calories = calories;
            this.protein = protein;
            this.carbs = carbs;
            this.fat = fat;
        }

        /**
         * Checks whether a nutritional value is valid.
         *
         * @param value nutritional value to validate
         * @return true if finite and nonnegative
         */
        private static boolean isValidNutrition(double value) {
            return Double.isFinite(value) && value >= 0;
        }

        /**
         * Returns the food identifier.
         *
         * @return unique food ID
         */
        public String getId() {
            return id;
        }

        /**
         * Returns the food name.
         *
         * @return food name
         */
        public String getName() {
            return name;
        }

        /**
         * Returns calories per 100 grams.
         *
         * @return calories in kcal
         */
        public double getCalories() {
            return calories;
        }

        /**
         * Returns protein per 100 grams.
         *
         * @return protein in grams
         */
        public double getProtein() {
            return protein;
        }

        /**
         * Returns carbohydrates per 100 grams.
         *
         * @return carbohydrates in grams
         */
        public double getCarbs() {
            return carbs;
        }

        /**
         * Returns fat per 100 grams.
         *
         * @return fat in grams
         */
        public double getFat() {
            return fat;
        }
    }
}
