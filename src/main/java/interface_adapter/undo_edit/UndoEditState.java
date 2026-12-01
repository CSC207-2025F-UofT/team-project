package interface_adapter.undo_edit;

/**
 * The state for the Undo Edit view model: the message shown after the user
 * pressed Undo. At most one of the two messages is set.
 */
public class UndoEditState {

    private String successMessage = null;
    private String errorMessage = null;

    /**
     * Returns the message shown after an edit was undone.
     *
     * @return the success message, or null if the last undo failed
     */
    public String getSuccessMessage() {
        return successMessage;
    }

    /**
     * Sets the message shown after an edit was undone.
     *
     * @param successMessage the success message, or null to clear it
     */
    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }

    /**
     * Returns the message shown when nothing was undone.
     *
     * @return the error message, or null if the last undo worked
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the message shown when nothing was undone.
     *
     * @param errorMessage the error message, or null to clear it
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}

