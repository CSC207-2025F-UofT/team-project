package interface_adapter.planned_meal.planned_meal_slot.remove_planned_meal_slot;

import use_case.planned_meal.planned_meal_slot.remove_planned_meal_slot.RemoveMealSlotInputBoundary;
import use_case.planned_meal.planned_meal_slot.remove_planned_meal_slot.RemoveMealSlotInputData;

import java.time.LocalDate;
import java.util.Objects;

/** Converts a UI request into the remove-slot use-case input. */
public final class RemovePlannedMealSlotController {
    private final RemoveMealSlotInputBoundary interactor;

    public RemovePlannedMealSlotController(RemoveMealSlotInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    public void execute(LocalDate date, String slotId) {
        interactor.execute(new RemoveMealSlotInputData(date, slotId));
    }
}
