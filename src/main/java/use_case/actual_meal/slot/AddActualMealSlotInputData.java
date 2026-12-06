package use_case.actual_meal.slot;

import java.time.LocalDate;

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