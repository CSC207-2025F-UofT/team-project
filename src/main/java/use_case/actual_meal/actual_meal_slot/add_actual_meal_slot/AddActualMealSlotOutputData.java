package use_case.actual_meal.actual_meal_slot.add_actual_meal_slot;

import java.time.LocalDate;

/** Details of an Actual meal slot after it has been saved. */
public final class AddActualMealSlotOutputData {
    private final LocalDate date;
    private final String slotId;
    private final String slotName;

    public AddActualMealSlotOutputData(
            LocalDate date, String slotId, String slotName) {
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
