package use_case.actual_meal.actual_meal_slot.add_actual_meal_slot;

import java.time.LocalDate;

/** Identifies the date and name of an Actual meal slot to create. */
public final class AddActualMealSlotInputData {
    private final LocalDate date;
    private final String name;

    public AddActualMealSlotInputData(LocalDate date, String name) {
        this.date = date;
        this.name = name;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getName() {
        return name;
    }
}
