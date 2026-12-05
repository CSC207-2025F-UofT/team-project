package use_case.delete_stamp;

/**
 * Output boundary for the Delete Stamp use case.
 */
public interface DeleteStampOutputBoundary {

    /**
     * The stamp was deleted.
     *
     * @param outputData whose stamp it was and its dish
     */
    void prepareSuccessView(DeleteStampOutputData outputData);

    /**
     * The stamp couldn't be deleted.
     *
     * @param errorMessage why not
     */
    void prepareFailView(String errorMessage);
}
