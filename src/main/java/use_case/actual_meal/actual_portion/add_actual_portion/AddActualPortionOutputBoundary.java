package use_case.actual_meal.actual_portion.add_actual_portion;

/** Presents choices, success, or failure without depending on Swing. */
public interface AddActualPortionOutputBoundary {
    void prepareFoodsView(AddActualPortionOptionsOutputData outputData);

    void prepareSuccessView(AddActualPortionOutputData outputData);

    void prepareFailView(String message);
}
