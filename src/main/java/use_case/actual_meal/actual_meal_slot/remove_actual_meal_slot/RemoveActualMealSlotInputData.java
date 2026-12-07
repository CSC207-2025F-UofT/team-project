package use_case.actual_meal.actual_meal_slot.remove_actual_meal_slot;

import java.time.LocalDate;

/** Identifies one Actual meal slot on a date. */
public final class RemoveActualMealSlotInputData {
    private final LocalDate date;
    private final String slotId;

    public RemoveActualMealSlotInputData(LocalDate date, String slotId) {
        this.date = date;
        this.slotId = slotId;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getSlotId() {
        return slotId;
    }
}
