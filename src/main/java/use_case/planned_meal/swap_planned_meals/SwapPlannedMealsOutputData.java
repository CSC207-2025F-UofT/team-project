package use_case.planned_meal.swap_planned_meals;

/** Calories in both slots and the daily plan after swapping their portions. */
public class SwapPlannedMealsOutputData {
    private final double firstMealCalories;
    private final double secondMealCalories;
    private final double dailyCalories;
    private final boolean caloriesComplete;

    public SwapPlannedMealsOutputData(double firstMealCalories,
                                      double secondMealCalories,
                                      double dailyCalories) {
        this(firstMealCalories, secondMealCalories, dailyCalories, true);
    }

    public SwapPlannedMealsOutputData(double firstMealCalories, double secondMealCalories,
                                      double dailyCalories, boolean caloriesComplete) {
        this.firstMealCalories = firstMealCalories;
        this.secondMealCalories = secondMealCalories;
        this.dailyCalories = dailyCalories;
        this.caloriesComplete = caloriesComplete;
    }

    public double getFirstMealCalories() {
        return firstMealCalories;
    }

    public double getSecondMealCalories() {
        return secondMealCalories;
    }

    public boolean areCaloriesComplete() {
        return caloriesComplete;
    }

    public double getDailyCalories() {
        return dailyCalories;
    }
}
