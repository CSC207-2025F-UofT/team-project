package interface_adapter.planned_meal.planned_portion.change_planned_portion;


import use_case.planned_meal.planned_portion.change_planned_portion.ChangePlannedPortionInputBoundary;
import use_case.planned_meal.planned_portion.change_planned_portion.ChangePlannedPortionInputData;

import java.time.LocalDate;
import java.util.Objects;

/** Identifies the Planned portion whose quantity the user wants to change. */
public class ChangePlannedPortionController {

    private final ChangePlannedPortionInputBoundary interactor;

    public ChangePlannedPortionController(
            ChangePlannedPortionInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    public void execute(LocalDate date, String mealSlotId,
                        int portionIndex, double newGrams) {
        interactor.execute(new ChangePlannedPortionInputData(
                date, mealSlotId, portionIndex, newGrams));
    }
}
