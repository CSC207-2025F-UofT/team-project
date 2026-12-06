package interface_adapter.actual_meal;

import use_case.actual_meal.food.ChangeActualFoodInputBoundary;
import use_case.actual_meal.food.ChangeActualFoodInputData;

import java.time.LocalDate;
import java.util.Objects;

/** Sends the selected Actual portion and new grams to the use case. */
public final class ChangeActualFoodController {
    private final ChangeActualFoodInputBoundary interactor;

    public ChangeActualFoodController(ChangeActualFoodInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    public void loadOptions(LocalDate date, String slotId) {
        interactor.loadOptions(date, slotId);
    }

    public void execute(LocalDate date, String slotId, String recordedMealId,
                        int portionIndex, double newGrams) {
        interactor.execute(new ChangeActualFoodInputData(
                date, slotId, recordedMealId, portionIndex, newGrams));
    }
}
