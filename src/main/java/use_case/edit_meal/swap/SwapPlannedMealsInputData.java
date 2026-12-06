package use_case.edit_meal.swap;

import java.time.LocalDate;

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
