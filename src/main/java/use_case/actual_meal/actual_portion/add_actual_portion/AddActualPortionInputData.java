package use_case.actual_meal.actual_portion.add_actual_portion;

import java.time.LocalDate;

/** Input for recording one consumed food portion in an Actual slot. */
public final class AddActualPortionInputData {
    private final LocalDate date;
    private final String slotId;
    private final String foodId;
    private final double grams;

    public AddActualPortionInputData(LocalDate date, String slotId,
                                     String foodId, double grams) {
        this.date = date;
        this.slotId = slotId;
        this.foodId = foodId;
        this.grams = grams;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getSlotId() {
        return slotId;
    }

    public String getFoodId() {
        return foodId;
    }

    public double getGrams() {
        return grams;
    }
}
