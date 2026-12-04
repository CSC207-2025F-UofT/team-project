package interface_adapter.food_bank.delete_food;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * View model for the Delete Food use case.
 *
 * <p>Stores presentation state following an attempt
 * to delete an existing food item.</p>
 *
 * <p>The DeleteFoodPresenter updates this view model
 * with either a successful result or an error message.
 * Registered listeners are notified so the Food Bank
 * view can respond without directly accessing the
 * interactor or repository.</p>
 *
 * <p>On success, the Food Bank can refresh its contents
 * to remove the deleted food from the displayed table.
 * On failure, the Food Bank can display the error message.</p>
 */
public class DeleteFoodViewModel {

    /** Property name used to notify listeners of a deletion result. */
    public static final String DELETE_RESULT_PROPERTY = "deleteResult";

    /** Manages property-change listeners. */
    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    /** Whether the most recent deletion succeeded. */
    private boolean success;

    /** Message describing the most recent deletion result. */
    private String message = "";

    /** Identifier of the successfully deleted food. */
    private String deletedFoodId;

    /**
     * Records the successful completion of a Delete Food request.
     *
     * <p>Stores the deleted food's ID and success message,
     * then notifies registered listeners.</p>
     *
     * @param foodId identifier of the deleted food
     * @param successMessage user-facing success message
     */
    public void setSuccess(String foodId, String successMessage) {
        boolean oldSuccess = success;

        success = true;
        deletedFoodId = foodId;
        message = successMessage;

        support.firePropertyChange(
                DELETE_RESULT_PROPERTY,
                oldSuccess,
                new Object());
    }

    /**
     * Records an unsuccessful Delete Food request.
     *
     * <p>Clears the previously deleted food ID to avoid
     * exposing stale information after a failed request.</p>
     *
     * @param errorMessage user-facing failure message
     */
    public void setFailure(String errorMessage) {
        boolean oldSuccess = success;

        success = false;
        deletedFoodId = null;
        message = errorMessage;

        support.firePropertyChange(
                DELETE_RESULT_PROPERTY,
                oldSuccess,
                new Object());
    }

    /**
     * Reports whether the most recent deletion succeeded.
     *
     * @return true if the deletion succeeded, false otherwise
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Returns the message describing the deletion result.
     *
     * @return success or failure message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns the identifier of the successfully deleted food.
     *
     * @return deleted food ID, or null if the last request failed
     */
    public String getDeletedFoodId() {
        return deletedFoodId;
    }

    /**
     * Registers a listener for deletion result notifications.
     *
     * @param listener listener to register
     */
    public void addPropertyChangeListener(
            PropertyChangeListener listener) {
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
}