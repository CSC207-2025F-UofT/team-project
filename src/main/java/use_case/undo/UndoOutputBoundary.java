package use_case.undo;

import java.util.List;

/**
 * The output boundary for the Undo use case.
 */
public interface UndoOutputBoundary {

    /**
     * Shows the student's courses after undoing.
     * @param courses the courses the student has now
     */
    void prepareSuccessView(List<String> courses);

    /**
     * Shows a message when there is nothing to undo.
     * @param errorMessage the explanation
     */
    void prepareFailView(String errorMessage);
}