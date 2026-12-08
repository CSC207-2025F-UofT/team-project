package use_case.actual_meal.actual_portion.remove_actual_portion;

/** Presents portion choices and the result of removing a portion. */
public interface RemoveActualPortionOutputBoundary {
    void prepareOptionsView(RemoveActualPortionOptionsOutputData outputData);

    void prepareSuccessView(RemoveActualPortionOutputData outputData);

    void prepareFailView(String message);
}
