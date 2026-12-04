package use_case.edit_meal.swap;

public class SwapPlannedMealsOutputData {
    private final double firstMealCalories;
    private final double secondMealCalories;
    private final double dailyCalories;

    public SwapPlannedMealsOutputData(double firstMealCalories,
                                      double secondMealCalories,
                                      double dailyCalories) {
        this.firstMealCalories = firstMealCalories;
        this.secondMealCalories = secondMealCalories;
        this.dailyCalories = dailyCalories;
    }

    public double getFirstMealCalories() {
        return firstMealCalories;
    }

    public double getSecondMealCalories() {
        return secondMealCalories;
    }

    public double getDailyCalories() {
        return dailyCalories;
    }
}
