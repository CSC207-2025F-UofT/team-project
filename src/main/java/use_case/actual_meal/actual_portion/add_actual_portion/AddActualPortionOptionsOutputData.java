package use_case.actual_meal.actual_portion.add_actual_portion;

import use_case.actual_meal.ActualFoodOption;

import java.util.List;

/** Food Bank choices for the Actual meal editor. */
public final class AddActualPortionOptionsOutputData {
    private final List<ActualFoodOption> foods;

    public AddActualPortionOptionsOutputData(List<ActualFoodOption> foods) {
        this.foods = List.copyOf(foods);
    }

    public List<ActualFoodOption> getFoods() {
        return foods;
    }
}
