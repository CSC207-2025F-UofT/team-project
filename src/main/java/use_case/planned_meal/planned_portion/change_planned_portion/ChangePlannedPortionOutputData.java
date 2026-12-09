package use_case.planned_meal.planned_portion.change_planned_portion;

import java.time.LocalDate;

/** Identity and nutrition of the Planned meal after resizing a portion. */
public class ChangePlannedPortionOutputData {

    private final LocalDate date;
    private final String mealId;
    private final String mealSlotId;
    private final double calories;
    private final double protein;
    private final double carbs;
    private final double fat;
    private final boolean complete;

    public ChangePlannedPortionOutputData(
            LocalDate date, String mealId, String mealSlotId,
            double calories, double protein, double carbs, double fat) {
        this(date, mealId, mealSlotId, calories, protein, carbs, fat, true);
    }

    public ChangePlannedPortionOutputData(
            LocalDate date, String mealId, String mealSlotId,
            double calories, double protein, double carbs, double fat, boolean complete) {
        this.date = date;
        this.mealId = mealId;
        this.mealSlotId = mealSlotId;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
        this.complete = complete;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getMealId() {
        return mealId;
    }

    public String getMealSlotId() {
        return mealSlotId;
    }

    public boolean isComplete() {
        return complete;
    }

    public double getCalories() {
        return calories;
    }

    public double getProtein() {
        return protein;
    }

    public double getCarbs() {
        return carbs;
    }

    public double getFat() {
        return fat;
    }
}
