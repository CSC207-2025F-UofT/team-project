package use_case.planned_meal.planned_portion.remove_planned_portion;

/** Remaining meal nutrition after removing one Planned portion. */
public class RemovePlannedPortionOutputData {
    private final double calories;
    private final double protein;
    private final double carbs;
    private final double fat;
    private final boolean complete;

    public RemovePlannedPortionOutputData(
            double calories, double protein,
            double carbs, double fat) {
        this(calories, protein, carbs, fat, true);
    }

    public RemovePlannedPortionOutputData(double calories, double protein, double carbs, double fat,
                                          boolean complete) {
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
        this.complete = complete;
    }

    public boolean isComplete() {
        return complete;
    }

    public double getCalories() { return calories; }
    public double getProtein() { return protein; }
    public double getCarbs() { return carbs; }
    public double getFat() { return fat; }
}
