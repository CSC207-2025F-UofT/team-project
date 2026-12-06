package interface_adapter.actual_meal;

import use_case.actual_meal.food.AddActualFoodInputBoundary;
import use_case.actual_meal.food.AddActualFoodInputData;

import java.time.LocalDate;
import java.util.Objects;

/** Sends Actual food actions from the view to the use case. */
public final class AddActualFoodController {
    private final AddActualFoodInputBoundary interactor;

    public AddActualFoodController(AddActualFoodInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    public void loadFoods() {
        interactor.loadFoods();
    }

    public void execute(LocalDate date, String slotId, String foodId, double grams) {
        interactor.execute(new AddActualFoodInputData(date, slotId, foodId, grams));
    }
}
