package use_case.delete_stamp;

/**
 * Input boundary for the Delete Stamp use case.
 */
public interface DeleteStampInputBoundary {

    /**
     * Deletes one of the user's dish stamps.
     *
     * @param inputData the user and the stamp to delete
     */
    void execute(DeleteStampInputData inputData);
}
