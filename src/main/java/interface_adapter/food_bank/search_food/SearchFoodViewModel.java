package interface_adapter.food_bank.search_food;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

/**
 * View model for the Search Food use case.
 *
 * <p>Stores presentation-ready food search results,
 * the success status, and the message displayed to
 * the user.</p>
 *
 * <p>The Search Food presenter converts use-case
 * output into the presentation-specific FoodData
 * objects stored by this view model.</p>
 *
 * <p>Registered listeners are notified whenever
 * search results change, allowing the Food Bank
 * view to update its displayed table.</p>
 *
 * <p>This class does not depend on use-case output
 * classes, domain entities, or Swing components.</p>
 */
public class SearchFoodViewModel {

    /** Property name for search result notifications. */
    public static final String SEARCH_RESULT_PROPERTY =
            "searchFoodResult";

    /** Foods matching the most recent search. */
    private List<FoodData> foods = List.of();

    /** Whether the most recent search succeeded. */
    private boolean success;

    /** Message describing the most recent search. */
    private String message = "";

    /** Manages property change notifications. */
    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    /**
     * Returns the foods matching the most recent search.
     *
     * @return immutable list of presentation-ready foods
     */
    public List<FoodData> getFoods() {
        return foods;
    }

    /**
     * Returns whether the most recent search succeeded.
     *
     * <p>A successful search may return an empty list
     * when no matching foods are found.</p>
     *
     * @return true if the search succeeded
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Returns the message describing the search result.
     *
     * @return user-facing status message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Updates the view model after a successful search.
     *
     * <p>Creates an immutable copy of the supplied
     * results and notifies registered listeners.</p>
     *
     * @param foods presentation-ready search results
     * @param message message describing the search
     * @throws IllegalArgumentException if an argument is null
     */
    public void setSuccessResult(
            List<FoodData> foods,
            String message) {

        if (foods == null || message == null) {
            throw new IllegalArgumentException(
                    "Search results and message cannot be null.");
        }

        this.foods = List.copyOf(foods);
        this.success = true;
        this.message = message;

        firePropertyChanged();
    }

    /**
     * Updates the view model after a failed search.
     *
     * <p>Clears previous results to avoid displaying
     * stale information.</p>
     *
     * @param errorMessage description of the failure
     * @throws IllegalArgumentException if the message is null
     */
    public void setFailureResult(String errorMessage) {

        if (errorMessage == null) {
            throw new IllegalArgumentException(
                    "Search error message cannot be null.");
        }

        this.foods = List.of();
        this.success = false;
        this.message = errorMessage;

        firePropertyChanged();
    }

    /**
     * Registers a listener for search result changes.
     *
     * @param listener property change listener
     * @throws IllegalArgumentException if listener is null
     */
    public void addPropertyChangeListener(
            PropertyChangeListener listener) {

        if (listener == null) {
            throw new IllegalArgumentException(
                    "Property change listener cannot be null.");
        }

        support.addPropertyChangeListener(listener);
    }

    /**
     * Removes a previously registered listener.
     *
     * @param listener listener to remove
     */
    public void removePropertyChangeListener(
            PropertyChangeListener listener) {

        support.removePropertyChangeListener(listener);
    }

    /**
     * Notifies registered listeners that search results
     * have changed.
     */
    private void firePropertyChanged() {
        support.firePropertyChange(
                SEARCH_RESULT_PROPERTY,
                null,
                this);
    }

    /**
     * Immutable presentation data for one food entry.
     *
     * <p>Contains the information required by the
     * Food Bank table, including the food's identifier,
     * name, and nutritional values per 100 grams.</p>
     *
     * <p>This class represents presentation data,
     * not a domain entity or a use-case output object.</p>
     */
    public static final class FoodData {

        /** Unique identifier of the food. */
        private final String id;

        /** Food name displayed in the table. */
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
         * Constructs a presentation-ready food entry.
         *
         * @param id unique food identifier
         * @param name food display name
         * @param calories calories per 100 grams
         * @param protein protein per 100 grams
         * @param carbs carbohydrates per 100 grams
         * @param fat fat per 100 grams
         * @throws IllegalArgumentException if values are invalid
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
         * Checks that a nutritional value is finite
         * and nonnegative.
         *
         * @param value nutritional value
         * @return true if the value is valid
         */
        private static boolean isValidNutrition(double value) {
            return Double.isFinite(value) && value >= 0;
        }

        /**
         * Returns the unique food identifier.
         *
         * @return food identifier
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