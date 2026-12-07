package use_case.actual_meal.actual_portion.remove_actual_portion;

import java.time.LocalDate;

/** Identifies the consumed portion to remove from one Actual slot. */
public final class RemoveActualPortionInputData {
    private final LocalDate date;
    private final String slotId;
    private final String recordedMealId;
    private final int portionIndex;

    public RemoveActualPortionInputData(LocalDate date, String slotId,
                                        String recordedMealId, int portionIndex) {
        this.date = date;
        this.slotId = slotId;
        this.recordedMealId = recordedMealId;
        this.portionIndex = portionIndex;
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
}
