package interface_adapter.add_side_quest;

/**
 * What the Add Side Quest screen should show after the user hits save.
 * Only one of the error or success message is set at a time, the other one is null.
 */
public class AddSideQuestState {
    private String errorMessage;
    private String successMessage;
    private String savedQuestId;

    /**
     * Gets the error to show, if saving didn't work.
     *
     * @return the error message, or null if there isn't one
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the error to show.
     *
     * @param errorMessage the error message, or null to clear it
     */
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /**
     * Gets the message to show when the quest got saved.
     *
     * @return the success message, or null if nothing's been saved
     */
    public String getSuccessMessage() {
        return successMessage;
    }

    /**
     * Sets the message to show when the quest got saved.
     *
     * @param successMessage the success message, or null to clear it
     */
    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }

    /**
     * Gets the id of the quest that was just saved, so other screens can open it.
     *
     * @return the quest id, or null if nothing's been saved
     */
    public String getSavedQuestId() {
        return savedQuestId;
    }

    /**
     * Sets the id of the quest that was just saved.
     *
     * @param savedQuestId the quest id, or null to clear it
     */
    public void setSavedQuestId(String savedQuestId) {
        this.savedQuestId = savedQuestId;
    }
}
