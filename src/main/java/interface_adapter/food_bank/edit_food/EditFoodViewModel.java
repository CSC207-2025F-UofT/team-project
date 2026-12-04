package interface_adapter.food_bank.edit_food;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * View model for the Edit Food use case.
 *
 * <p>Stores presentation state following an attempt to
 * update an existing food item.</p>
 *
 * <p>The EditFoodPresenter updates this view model with
 * either a successful result or an error message. Registered
 * listeners are notified so the EditFoodDialog can react
 * without directly accessing the interactor or repository.</p>
 *
 * <p>On success, the dialog can close and request a refresh
 * of the Food Bank view. On failure, it remains open and
 * displays the error message.</p>
 */
public class EditFoodViewModel {

    /** Property name used to notify listeners of an edit result. */
    public static final String EDIT_RESULT_PROPERTY = "editResult";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    private boolean success;
    private String message = "";
    private String updatedFoodId;

    /**
     * Records the successful completion of an Edit Food request.
     *
     * <p>Stores the updated food's ID so the Food Bank
     * can locate the edited row after refreshing.</p>
     *
     * @param foodId ID of the successfully updated food
     * @param successMessage user-facing confirmation message
     */
    public void setSuccess(
            String foodId,
            String successMessage) {

        boolean oldSuccess = success;

        success = true;
        updatedFoodId = foodId;
        message = successMessage;

        support.firePropertyChange(
                EDIT_RESULT_PROPERTY,
                oldSuccess,
                new Object());
    }

    /**
     * Records an unsuccessful Edit Food request.
     *
     * <p>Clears the ID of any previously updated food
     * to avoid presenting stale success information.</p>
     *
     * @param errorMessage user-facing failure message
     */
    public void setFailure(String errorMessage) {
        boolean oldSuccess = success;

        success = false;
        updatedFoodId = null;
        message = errorMessage;

        support.firePropertyChange(
                EDIT_RESULT_PROPERTY,
                oldSuccess,
                new Object());
    }

    /**
     * Reports whether the most recent edit succeeded.
     *
     * @return true if the most recent edit succeeded
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Returns the most recent success or failure message.
     *
     * @return user-facing result message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns the ID of the most recently updated food.
     *
     * @return updated food ID, or null if the edit failed
     */
    public String getUpdatedFoodId() {
        return updatedFoodId;
    }

    /**
     * Registers a listener for changes to the edit result.
     *
     * @param listener listener to register
     */
    public void addPropertyChangeListener(
            PropertyChangeListener listener) {

        support.addPropertyChangeListener(listener);
    }

    /**
     * Removes a previously registered property change listener.
     *
     * @param listener listener to remove
     */
    public void removePropertyChangeListener(
            PropertyChangeListener listener) {

        support.removePropertyChangeListener(listener);
    }
}
