package interface_adapter.planned_meal.planned_portion.remove_planned_portion;

import use_case.planned_meal.planned_portion.remove_planned_portion.RemovePlannedPortionInputBoundary;
import use_case.planned_meal.planned_portion.remove_planned_portion.RemovePlannedPortionInputData;

import java.time.LocalDate;
import java.util.Objects;

/** Identifies a Planned portion to remove and forwards the request. */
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
