package interface_adapter.planned_meal.swap_planned_meals;

import use_case.planned_meal.swap_planned_meals.SwapPlannedMealsInputBoundary;
import use_case.planned_meal.swap_planned_meals.SwapPlannedMealsInputData;

import java.time.LocalDate;
import java.util.Objects;

/** Forwards a same-date, two-slot Planned meal swap request. */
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
