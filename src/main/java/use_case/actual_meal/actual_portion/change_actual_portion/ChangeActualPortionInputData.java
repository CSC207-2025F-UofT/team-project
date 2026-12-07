package use_case.actual_meal.actual_portion.change_actual_portion;

import java.time.LocalDate;

/** Identifies one consumed portion and its replacement quantity. */
public final class ChangeActualPortionInputData {
    private final LocalDate date;
    private final String slotId;
    private final String recordedMealId;
    private final int portionIndex;
    private final double newGrams;

    public ChangeActualPortionInputData(LocalDate date, String slotId,
                                        String recordedMealId, int portionIndex,
                                        double newGrams) {
        this.date = date;
        this.slotId = slotId;
        this.recordedMealId = recordedMealId;
        this.portionIndex = portionIndex;
        this.newGrams = newGrams;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getSlotId() {
        return slotId;
    }

    public String getRecordedMealId() {
        return recordedMealId;
    }

    public int getPortionIndex() {
        return portionIndex;
    }

    public double getNewGrams() {
        return newGrams;
    }
}
