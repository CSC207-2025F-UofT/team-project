package use_case.planned_meal.planned_meal_slot.add_planned_meal_slot;

import java.time.LocalDate;

/** Request to insert an empty meal slot after another slot. */
public final class AddMealSlotInputData {
    private final LocalDate date;
    private final String afterSlotId;
    private final String name;

    public AddMealSlotInputData(LocalDate date, String afterSlotId, String name) {
        this.date = date;
        this.afterSlotId = afterSlotId;
        this.name = name;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getAfterSlotId() {
        return afterSlotId;
    }

    public String getName() {
        return name;
    }
}
