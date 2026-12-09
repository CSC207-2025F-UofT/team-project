package interface_adapter.actual_meal.actual_portion.remove_actual_portion;

import use_case.actual_meal.actual_portion.remove_actual_portion.RemoveActualPortionInputBoundary;
import use_case.actual_meal.actual_portion.remove_actual_portion.RemoveActualPortionInputData;

import java.time.LocalDate;
import java.util.Objects;

/** Sends a selected consumed portion to the removal use case. */
public final class RemoveActualPortionController {
    private final RemoveActualPortionInputBoundary interactor;

    public RemoveActualPortionController(RemoveActualPortionInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    public void loadOptions(LocalDate date, String slotId) {
        interactor.loadOptions(date, slotId);
    }

    public void execute(LocalDate date, String slotId,
                        String recordedMealId, int portionIndex) {
        interactor.execute(new RemoveActualPortionInputData(
                date, slotId, recordedMealId, portionIndex));
    }
}
