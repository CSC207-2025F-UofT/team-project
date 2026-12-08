package use_case.actual_meal.actual_meal_slot.remove_actual_meal_slot;

import java.time.LocalDate;

/** Identifies the Actual meal slot that was removed. */
public final class RemoveActualMealSlotOutputData {
    private final LocalDate date;
    private final String slotId;
    private final String slotName;

    public RemoveActualMealSlotOutputData(LocalDate date, String slotId, String slotName) {
        this.date = date;
        this.slotId = slotId;
        this.slotName = slotName;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getSlotId() {
        return slotId;
    }

    public String getSlotName() {
        return slotName;
    }
}
