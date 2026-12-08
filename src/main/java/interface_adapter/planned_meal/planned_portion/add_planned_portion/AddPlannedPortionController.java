package interface_adapter.planned_meal.planned_portion.add_planned_portion;

import use_case.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionInputBoundary;
import use_case.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionInputData;

import java.time.LocalDate;
import java.util.Objects;

/** Forwards Planned portion choices and add requests to the input boundary. */
public class AddPlannedPortionController {

    private final AddPlannedPortionInputBoundary interactor;

    public AddPlannedPortionController(
            AddPlannedPortionInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    public void loadOptions(LocalDate date) {
        interactor.loadOptions(date);
    }

    public void execute(LocalDate date, String mealSlotId,
                        String foodId, double grams) {
        interactor.execute(new AddPlannedPortionInputData(
                date, mealSlotId, foodId, grams));
    }

    public void loadPortions(LocalDate date, String mealSlotId) {
        interactor.loadPortions(date, mealSlotId);
    }
}
