package interface_adapter.edit_planned_meal;

import use_case.edit_meal.swap.SwapPlannedMealsInputBoundary;
import use_case.edit_meal.swap.SwapPlannedMealsInputData;

import java.time.LocalDate;
import java.util.Objects;

public class SwapPlannedMealsController {
    private final SwapPlannedMealsInputBoundary swapInteractor;

    public SwapPlannedMealsController(SwapPlannedMealsInputBoundary swapInteractor) {
        this.swapInteractor = Objects.requireNonNull(swapInteractor);
    }

    public void swap(LocalDate date, String firstSlotId, String secondSlotId) {
        swapInteractor.execute(
                new SwapPlannedMealsInputData(date, firstSlotId, secondSlotId));
    }
}
