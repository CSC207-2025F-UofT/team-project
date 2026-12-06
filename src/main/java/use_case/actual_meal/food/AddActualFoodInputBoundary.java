package use_case.actual_meal.food;

/** Operations needed to add a consumed food portion. */
public interface AddActualFoodInputBoundary {
    void loadFoods();

    void execute(AddActualFoodInputData inputData);
}
