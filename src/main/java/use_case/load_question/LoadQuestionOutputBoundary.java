package use_case.load_question;

/**
 * The OutputBoundary for the LoadQuestion use case
 */
public interface LoadQuestionOutputBoundary {
    /**
     * The method that is called when the use case is executed successfully.
     * @param outputData The output data from this use case
     */
    void prepareSuccessView(LoadQuestionOutputData outputData);

    /**
     * The method that is called when the use case encounters an error.
     * @param errorMessage The error the use case encountered
     */
    void prepareFailView(String errorMessage);
}
