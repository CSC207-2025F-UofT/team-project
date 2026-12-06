package use_case.actual_meal.food;

import java.util.List;

/** Food Bank choices for the Actual meal editor. */
public final class AddActualFoodOptionsOutputData {
    private final List<ActualFoodOption> foods;

    public AddActualFoodOptionsOutputData(List<ActualFoodOption> foods) {
        this.foods = List.copyOf(foods);
    }

    public List<ActualFoodOption> getFoods() {
        return foods;
    }
}
