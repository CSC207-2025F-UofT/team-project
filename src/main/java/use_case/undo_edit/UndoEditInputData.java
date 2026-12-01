package use_case.undo_edit;

/**
 * The input data for the Undo Edit use case: which recipe to undo.
 */
public class UndoEditInputData {
    private final String apiId;

    /**
     * Creates the input data.
     *
     * @param apiId the TheMealDB id of the recipe whose last edit should be undone
     */
    public UndoEditInputData(String apiId) {
        this.apiId = apiId;
    }

    /**
     * Returns the TheMealDB id of the recipe to undo.
     *
     * @return the recipe's apiId
     */
    public String getApiId() {
        return apiId;
    }
}
