package use_case.daily_summary;

import entity.NutritionTotals;

import java.time.LocalDate;
import java.util.List;

/**
 * Data transfer object for the daily summary output.
 */
public class DailySummaryOutputData {

    private final LocalDate date;
    private final List<MealSummaryData> plannedMeals;
    private final List<MealSummaryData> actualMeals;
    private final NutritionTotals plannedTotal;
    private final NutritionTotals actualTotal;
    private final boolean planExists;

    /**
     * Creates a new daily summary output data instance.
     *
     * @param date the selected calendar date
     * @param plannedMeals the planned meal summaries
     * @param actualMeals the recorded meal summaries
     * @param plannedTotal the total planned nutrition
     * @param actualTotal the total recorded nutrition
     * @param planExists whether a meal plan exists
     */
    public DailySummaryOutputData(
            LocalDate date,
            List<MealSummaryData> plannedMeals,
            List<MealSummaryData> actualMeals,
            NutritionTotals plannedTotal,
            NutritionTotals actualTotal,
            boolean planExists) {

        this.date = date;
        this.plannedMeals = List.copyOf(plannedMeals);
        this.actualMeals = List.copyOf(actualMeals);
        this.plannedTotal = plannedTotal;
        this.actualTotal = actualTotal;
        this.planExists = planExists;
    }

    /**
     * Returns the date.
     *
     * @return the date
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * Returns the planned meals.
     *
     * @return the planned meals
     */
    public List<MealSummaryData> getPlannedMeals() {
        return plannedMeals;
    }

    /**
     * Returns the actual meals.
     *
     * @return the actual meals
     */
    public List<MealSummaryData> getActualMeals() {
        return actualMeals;
    }

    /**
     * Returns the planned total.
     *
     * @return the planned total
     */
    public NutritionTotals getPlannedTotal() {
        return plannedTotal;
    }

    /**
     * Returns the actual total.
     *
     * @return the actual total
     */
    public NutritionTotals getActualTotal() {
        return actualTotal;
    }

    /**
     * Checks whether plan exists.
     *
     * @return whether the condition is satisfied
     */
    public boolean isPlanExists() {
        return planExists;
    }
}
