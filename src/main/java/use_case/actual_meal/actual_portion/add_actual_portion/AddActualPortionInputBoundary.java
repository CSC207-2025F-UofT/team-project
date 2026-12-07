package use_case.actual_meal.actual_portion.add_actual_portion;

/** Operations needed to add a consumed food portion. */
public interface AddActualPortionInputBoundary {
    void loadFoods();

    void execute(AddActualPortionInputData inputData);
}
