package interface_adapter.actual_meal.actual_meal_slot.add_actual_meal_slot;

import use_case.actual_meal.actual_meal_slot.add_actual_meal_slot.AddActualMealSlotInputBoundary;
import use_case.actual_meal.actual_meal_slot.add_actual_meal_slot.AddActualMealSlotInputData;

import java.time.LocalDate;
import java.util.Objects;

/** Converts a date and name into an Actual meal slot creation request. */
public final class AddActualMealSlotController {
    private final AddActualMealSlotInputBoundary interactor;

    public AddActualMealSlotController(AddActualMealSlotInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    public void execute(LocalDate date, String name) {
        interactor.execute(new AddActualMealSlotInputData(date, name));
    }
}
