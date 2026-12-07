package use_case.planned_meal.planned_meal_slot;

import java.time.LocalDate;

/** Result of changing the meal slots for one daily plan. */
public final class MealSlotUpdateOutputData {
    private final LocalDate date;
    private final String slotId;
    private final int slotCount;
    private final double dailyCalories;

    public MealSlotUpdateOutputData(LocalDate date, String slotId,
                                    int slotCount, double dailyCalories) {
        this.date = date;
        this.slotId = slotId;
        this.slotCount = slotCount;
        this.dailyCalories = dailyCalories;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getSlotId() {
        return slotId;
    }

    public int getSlotCount() {
        return slotCount;
    }

    public double getDailyCalories() {
        return dailyCalories;
    }
}
