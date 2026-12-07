package interface_adapter.actual_meal.actual_portion.add_actual_portion;

import use_case.actual_meal.actual_portion.add_actual_portion.AddActualPortionInputBoundary;
import use_case.actual_meal.actual_portion.add_actual_portion.AddActualPortionInputData;

import java.time.LocalDate;
import java.util.Objects;

/** Sends Actual food actions from the view to the use case. */
public final class AddActualPortionController {
    private final AddActualPortionInputBoundary interactor;

    public AddActualPortionController(AddActualPortionInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    public void loadFoods() {
        interactor.loadFoods();
    }

    public void execute(LocalDate date, String slotId, String foodId, double grams) {
        interactor.execute(new AddActualPortionInputData(date, slotId, foodId, grams));
    }
}
