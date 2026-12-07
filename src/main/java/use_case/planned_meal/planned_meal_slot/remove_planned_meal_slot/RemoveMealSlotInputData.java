package use_case.planned_meal.planned_meal_slot.remove_planned_meal_slot;

import java.time.LocalDate;

/** Request to remove a slot and its planned meal from one day's plan. */
public final class RemoveMealSlotInputData {
    private final LocalDate date;
    private final String slotId;

    public RemoveMealSlotInputData(LocalDate date, String slotId) {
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
