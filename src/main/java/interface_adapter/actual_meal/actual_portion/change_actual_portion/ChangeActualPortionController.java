package interface_adapter.actual_meal.actual_portion.change_actual_portion;

import use_case.actual_meal.actual_portion.change_actual_portion.ChangeActualPortionInputBoundary;
import use_case.actual_meal.actual_portion.change_actual_portion.ChangeActualPortionInputData;

import java.time.LocalDate;
import java.util.Objects;

/** Sends the selected Actual portion and new grams to the use case. */
public final class ChangeActualPortionController {
    private final ChangeActualPortionInputBoundary interactor;

    public ChangeActualPortionController(ChangeActualPortionInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    public void loadOptions(LocalDate date, String slotId) {
        interactor.loadOptions(date, slotId);
    }

    public void execute(LocalDate date, String slotId, String recordedMealId,
                        int portionIndex, double newGrams) {
        interactor.execute(new ChangeActualPortionInputData(
                date, slotId, recordedMealId, portionIndex, newGrams));
    }
}
