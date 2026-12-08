package interface_adapter.food_bank.import_food;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

/**
 * View model for the Import Food use case.
 *
 * <p>Stores presentation-ready results from an external
 * nutritional database search, including matching foods,
 * nutritional values, and status messages.</p>
 *
 * <p>The Import Food presenter updates this view model
 * after the use case completes. Registered listeners are
 * notified through JavaBeans property change events.</p>
 *
 * <p>Each search result is represented by a presentation
 * data object rather than an external API response or
 * domain entity.</p>
 *
 * <p>The presenter must publish updates on the Swing
 * Event Dispatch Thread (EDT) when this view model is
 * observed by Swing components.</p>
 */
public class ImportFoodViewModel {

    /** Property name used to notify listeners of search results. */
    public static final String SEARCH_RESULT_PROPERTY =
            "importFoodSearchResult";

    /** Notifies registered listeners when search results change. */
    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    /** Matching foods prepared for display. */
    private List<FoodData> foods = List.of();

    /** Whether the most recent search completed successfully. */
    private boolean success;

    /** Message describing the most recent search outcome. */
    private String message = "";

    /**
     * Returns the foods matching the most recent search.
     *
     * @return immutable list of presentation-ready food results
     */
    public List<FoodData> getFoods() {
        return foods;
    }

    /**
     * Returns whether the most recent search succeeded.
     *
     * <p>A successful search may contain no matching foods.
     * An empty result list does not necessarily indicate
     * a search failure.</p>
     *
     * @return true if the search succeeded
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Returns the message describing the latest search outcome.
     *
     * @return success, empty-result, or failure message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Updates the view model after a successful search.
     *
     * <p>Replaces the previous search results and notifies
     * registered listeners to refresh the interface.</p>
     *
     * @param foods matching foods prepared by the presenter
     * @param message message describing the search outcome
     */
    void setSuccess(List<FoodData> foods, String message) {
        this.foods = List.copyOf(foods);
        this.success = true;
        this.message = message;

        firePropertyChanged();
    }

    /**
     * Updates the view model after an unsuccessful search.
     *
     * <p>Clears any previously displayed results to avoid
     * presenting outdated nutritional information.</p>
     *
     * @param errorMessage message describing the failure
     */
    void setFailure(String errorMessage) {
        this.foods = List.of();
        this.success = false;
        this.message = errorMessage;

        firePropertyChanged();
    }

    /**
     * Registers a listener for Import Food search updates.
     *
     * @param listener listener to register
     */
    public void addPropertyChangeListener(
            PropertyChangeListener listener) {

        support.addPropertyChangeListener(
                SEARCH_RESULT_PROPERTY, listener);
    }

    /**
     * Removes a previously registered listener.
     *
     * <p>This is useful when closing an Import Food dialog
     * to avoid retaining listeners associated with
     * disposed Swing components.</p>
     *
     * @param listener listener to remove
     */
    public void removePropertyChangeListener(
            PropertyChangeListener listener) {

        support.removePropertyChangeListener(
                SEARCH_RESULT_PROPERTY, listener);
    }

    /**
     * Notifies listeners that the search results have changed.
     */
    private void firePropertyChanged() {
        support.firePropertyChange(
                SEARCH_RESULT_PROPERTY, null, this);
    }

    /**
     * Presentation data representing one external food.
     *
     * <p>Contains only the information needed by the
     * Import Food dialog to display search results and
     * allow the user to select a food.</p>
     *
     * <p>All nutritional values are expressed per 100 grams.
     * This class is immutable.</p>
     */
    public static final class FoodData {

        /** Identifier assigned by the external provider. */
        private final String externalId;

        /** Food name displayed to the user. */
        private final String name;

        /** Energy in kilocalories per 100 grams. */
        private final double calories;

        /** Protein in grams per 100 grams. */
        private final double protein;

        /** Carbohydrates in grams per 100 grams. */
        private final double carbs;

        /** Fat in grams per 100 grams. */
        private final double fat;

        /**
         * Constructs a presentation-ready food result.
         *
         * @param externalId external food identifier
         * @param name display name
         * @param calories kilocalories per 100 grams
         * @param protein protein in grams per 100 grams
         * @param carbs carbohydrates in grams per 100 grams
         * @param fat fat in grams per 100 grams
         */
        public FoodData(
                String externalId,
                String name,
                double calories,
                double protein,
                double carbs,
                double fat) {

            this.externalId = externalId;
            this.name = name;
            this.calories = calories;
            this.protein = protein;
            this.carbs = carbs;
            this.fat = fat;
        }

        /**
         * Returns the external food identifier.
         *
         * @return external identifier
         */
        public String getExternalId() {
            return externalId;
        }

        /**
         * Returns the food name.
         *
         * @return display name
         */
        public String getName() {
            return name;
        }

        /**
         * Returns calories per 100 grams.
         *
         * @return energy in kilocalories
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