package use_case.actual_meal.food;

/** Presents portion choices and the result of removing a portion. */
public interface RemoveActualFoodOutputBoundary {
    void prepareOptionsView(RemoveActualFoodOptionsOutputData outputData);

    void prepareSuccessView(RemoveActualFoodOutputData outputData);

    void prepareFailView(String message);
}
