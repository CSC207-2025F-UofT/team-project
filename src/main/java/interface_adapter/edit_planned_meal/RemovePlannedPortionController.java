package interface_adapter.edit_planned_meal;

import use_case.edit_meal.remove.RemovePlannedPortionInputBoundary;
import use_case.edit_meal.remove.RemovePlannedPortionInputData;

import java.time.LocalDate;
import java.util.Objects;

public class RemovePlannedPortionController {
    private final RemovePlannedPortionInputBoundary interactor;

    public RemovePlannedPortionController(
            RemovePlannedPortionInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    public void execute(
            LocalDate date, String mealSlotId, int portionIndex) {
        interactor.execute(new RemovePlannedPortionInputData(
                date, mealSlotId, portionIndex));
    }
}