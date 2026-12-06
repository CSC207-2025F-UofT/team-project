package interface_adapter.actual_meal;

import use_case.actual_meal.slot.AddActualMealSlotInputBoundary;
import use_case.actual_meal.slot.AddActualMealSlotInputData;

import java.time.LocalDate;
import java.util.Objects;

public final class AddActualMealSlotController {
    private final AddActualMealSlotInputBoundary interactor;

    public AddActualMealSlotController(AddActualMealSlotInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    public void execute(LocalDate date, String name) {
        interactor.execute(new AddActualMealSlotInputData(date, name));
    }
}