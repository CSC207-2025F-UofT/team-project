package use_case.actual_meal.actual_portion.change_actual_portion;

/** Presents choices and the result of changing consumed grams. */
public interface ChangeActualPortionOutputBoundary {
    void prepareOptionsView(ChangeActualPortionOptionsOutputData outputData);

    void prepareSuccessView(ChangeActualPortionOutputData outputData);

    void prepareFailView(String message);
}
