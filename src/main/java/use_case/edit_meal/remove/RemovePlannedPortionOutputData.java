package use_case.edit_meal.remove;

public class RemovePlannedPortionOutputData {
    private final double calories;
    private final double protein;
    private final double carbs;
    private final double fat;

    public RemovePlannedPortionOutputData(
            double calories, double protein,
            double carbs, double fat) {
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
    }

    public double getCalories() { return calories; }
    public double getProtein() { return protein; }
    public double getCarbs() { return carbs; }
    public double getFat() { return fat; }
}
