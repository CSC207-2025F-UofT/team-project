package interface_adapter.actual_meal.actual_meal_slot.remove_actual_meal_slot;

import use_case.actual_meal.actual_meal_slot.remove_actual_meal_slot.RemoveActualMealSlotInputBoundary;
import use_case.actual_meal.actual_meal_slot.remove_actual_meal_slot.RemoveActualMealSlotInputData;

import java.time.LocalDate;
import java.util.Objects;

/** Converts a UI selection into the remove-slot use case input. */
public final class RemoveActualMealSlotController {
    private final RemoveActualMealSlotInputBoundary interactor;

    public RemoveActualMealSlotController(RemoveActualMealSlotInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    public void loadOptions(LocalDate date) {
        interactor.loadOptions(date);
    }

    public void execute(LocalDate date, String slotId) {
        interactor.execute(new RemoveActualMealSlotInputData(date, slotId));
    }
}
