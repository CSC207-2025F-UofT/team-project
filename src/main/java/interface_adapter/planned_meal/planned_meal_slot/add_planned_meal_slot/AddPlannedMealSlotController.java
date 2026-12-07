package interface_adapter.planned_meal.planned_meal_slot.add_planned_meal_slot;

import use_case.planned_meal.planned_meal_slot.add_planned_meal_slot.AddMealSlotInputBoundary;
import use_case.planned_meal.planned_meal_slot.add_planned_meal_slot.AddMealSlotInputData;

import java.time.LocalDate;
import java.util.Objects;

/** Converts a UI request into the add-slot use-case input. */
public final class AddPlannedMealSlotController {
    private final AddMealSlotInputBoundary interactor;

    public AddPlannedMealSlotController(AddMealSlotInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    public void execute(LocalDate date, String afterSlotId, String name) {
        interactor.execute(new AddMealSlotInputData(date, afterSlotId, name));
    }
}
