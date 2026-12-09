package use_case.planned_meal.swap_planned_meals;

import java.time.LocalDate;

/** Identifies two Planned meal slots on one date whose contents will be swapped. */
public class SwapPlannedMealsInputData {
    private final LocalDate date;
    private final String firstSlotId;
    private final String secondSlotId;

    public SwapPlannedMealsInputData(LocalDate date, String firstSlotId,
                                     String secondSlotId) {
        this.date = date;
        this.firstSlotId = firstSlotId;
        this.secondSlotId = secondSlotId;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getFirstSlotId() {
        return firstSlotId;
    }

    public String getSecondSlotId() {
        return secondSlotId;
    }
}
