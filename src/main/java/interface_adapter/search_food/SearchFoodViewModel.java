package interface_adapter.search_food;

import use_case.search_food.SearchFoodOutputData.FoodData;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * View model for the Search Food use case.
 *
 * <p>Stores matching food entries, the success status,
 * and the user-facing message of the most recent search.
 *
 * <p>Notifies registered listeners whenever the search
 * results are updated by the presenter.
 *
 * <p>Food entries are represented by immutable FoodData
 * objects rather than domain entities.
 *
 * <p>The UI state is stored directly in this class
 * instead of using a separate state object.
 */
public class SearchFoodViewModel {

    /**
     * Property name used when notifying listeners
     * that search results have changed.
     */
    public static final String SEARCH_RESULT_PROPERTY =
            "searchFoodResult";

    /** Foods matching the most recent search query. */
    private List<FoodData> foods = new ArrayList<>();

    /** Whether the most recent search succeeded. */
    private boolean success;

    /** Message describing the most recent search result. */
    private String message = "";

    /** Manages property change notifications. */
    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    /**
     * Returns the matching food entries.
     *
     * <p>The returned list is unmodifiable to prevent
     * callers from changing the view model's stored results.
     *
     * @return unmodifiable list of matching food entries
     */
    public List<FoodData> getFoods() {
        return Collections.unmodifiableList(foods);
    }

    /**
     * Returns whether the most recent search succeeded.
     *
     * <p>A search with no matching foods is still considered
     * successful.
     *
     * @return true if the search succeeded, false otherwise
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Returns the message describing the search result.
     *
     * @return user-facing success or failure message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Updates the view model after a successful search.
     *
     * <p>Creates a defensive copy of the supplied list
     * and notifies listeners after all fields are updated.
     *
     * <p>An empty list is a valid successful result.
     *
     * @param foods matching food entries
     * @param message result message to display
     * @throws IllegalArgumentException if an argument is null
     */
    public void setSuccessResult(
            List<FoodData> foods,
            String message) {

        if (foods == null || message == null) {
            throw new IllegalArgumentException(
                    "Search results and message cannot be null.");
        }

        this.foods = new ArrayList<>(foods);
        this.success = true;
        this.message = message;

        firePropertyChanged();
    }

    /**
     * Updates the view model after a failed search.
     *
     * <p>Clears previous results to avoid displaying
     * stale food information following a failure.
     *
     * @param errorMessage description of the failure
     * @throws IllegalArgumentException if errorMessage is null
     */
    public void setFailureResult(String errorMessage) {

        if (errorMessage == null) {
            throw new IllegalArgumentException(
                    "Search error message cannot be null.");
        }

        this.foods = new ArrayList<>();
        this.success = false;
        this.message = errorMessage;

        firePropertyChanged();
    }

    /**
     * Registers a listener for search result updates.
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
     *
     * <p>The Food Bank view will observe this property
     * and update its displayed table accordingly.
     */
    private void firePropertyChanged() {
        support.firePropertyChange(
                SEARCH_RESULT_PROPERTY,
                null,
                this);
    }
}
