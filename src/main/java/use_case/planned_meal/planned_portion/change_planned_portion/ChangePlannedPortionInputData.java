package use_case.planned_meal.planned_portion.change_planned_portion;

import java.time.LocalDate;

/** Identifies a Planned portion and the new quantity to assign it. */
public class ChangePlannedPortionInputData {

    private final LocalDate date;
    private final String mealSlotId;
    private final int portionIndex;
    private final double newGrams;

    public ChangePlannedPortionInputData(
            LocalDate date, String mealSlotId,
            int portionIndex, double newGrams) {
        this.date = date;
        this.mealSlotId = mealSlotId;
        this.portionIndex = portionIndex;
        this.newGrams = newGrams;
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

    public double getNewGrams() {
        return newGrams;
    }
}
