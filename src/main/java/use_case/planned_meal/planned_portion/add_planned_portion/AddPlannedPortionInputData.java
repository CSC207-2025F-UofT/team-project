package use_case.planned_meal.planned_portion.add_planned_portion;

import java.time.LocalDate;

/** Identifies the food and quantity to add to a scheduled Planned meal. */
public class AddPlannedPortionInputData {

    private final LocalDate date;
    private final String mealSlotId;
    private final String foodId;
    private final double grams;

    public AddPlannedPortionInputData(LocalDate date, String mealSlotId,
                                      String foodId, double grams) {
        this.date = date;
        this.mealSlotId = mealSlotId;
        this.foodId = foodId;
        this.grams = grams;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getMealSlotId() {
        return mealSlotId;
    }

    public String getFoodId() {
        return foodId;
    }

    public double getGrams() {
        return grams;
    }
}
