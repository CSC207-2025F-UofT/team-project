package interface_adapter.actual_meal;

import use_case.actual_meal.food.RemoveActualFoodInputBoundary;
import use_case.actual_meal.food.RemoveActualFoodInputData;

import java.time.LocalDate;
import java.util.Objects;

/** Sends a selected consumed portion to the removal use case. */
public final class RemoveActualFoodController {
    private final RemoveActualFoodInputBoundary interactor;

    public RemoveActualFoodController(RemoveActualFoodInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    public void loadOptions(LocalDate date, String slotId) {
        interactor.loadOptions(date, slotId);
    }

    public void execute(LocalDate date, String slotId,
                        String recordedMealId, int portionIndex) {
        interactor.execute(new RemoveActualFoodInputData(
                date, slotId, recordedMealId, portionIndex));
    }
}
