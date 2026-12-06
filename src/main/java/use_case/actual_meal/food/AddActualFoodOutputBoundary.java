package use_case.actual_meal.food;

/** Presents choices, success, or failure without depending on Swing. */
public interface AddActualFoodOutputBoundary {
    void prepareFoodsView(AddActualFoodOptionsOutputData outputData);

    void prepareSuccessView(AddActualFoodOutputData outputData);

    void prepareFailView(String message);
}
