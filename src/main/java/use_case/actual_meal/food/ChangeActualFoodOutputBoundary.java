package use_case.actual_meal.food;

/** Presents choices and the result of changing consumed grams. */
public interface ChangeActualFoodOutputBoundary {
    void prepareOptionsView(ChangeActualFoodOptionsOutputData outputData);

    void prepareSuccessView(ChangeActualFoodOutputData outputData);

    void prepareFailView(String message);
}
