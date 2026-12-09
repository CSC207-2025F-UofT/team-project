package use_case.planned_meal.planned_portion.remove_planned_portion;

import java.time.LocalDate;

/** Identifies one food portion in a scheduled Planned meal. */
public class RemovePlannedPortionInputData {
    private final LocalDate date;
    private final String mealSlotId;
    private final int portionIndex;

    public RemovePlannedPortionInputData(
            LocalDate date, String mealSlotId, int portionIndex) {
        this.date = date;
        this.mealSlotId = mealSlotId;
        this.portionIndex = portionIndex;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getMealSlotId() {
        return mealSlotId;
    }

    public int getPortionIndex() {
        return portionIndex;
    }
}
